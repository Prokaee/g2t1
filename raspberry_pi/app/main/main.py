import os
import asyncio
import logging
import signal
import traceback
import main.communication.backend_register as backend_register
from main.database.database import get_session
from main.logger import logger


shutdown_event = asyncio.Event()
background_tasks = list()


async def run_with_session(task_func):
    async with get_session() as session:
        return await task_func(session)


async def setup():
    """
    Performs initial async setup logic (e.g. loading BLE, REST, etc.).
    This runs once before the main loop starts.
    """
    try:
        await run_with_session(backend_register.register)
    except Exception as e:
        logger.error(f"Setup failed: {e}", exc_info=True)
        shutdown_event.set()



async def main_loop():
    """
    The main application loop that runs until shutdown is triggered.
    Simulates periodic work and handles cancellation gracefully.
    """
    logger.info("Starting main loop")
    try:
        while not shutdown_event.is_set():

            logger.info("Main loop heartbeat...")
            await asyncio.sleep(1)  # Simuliert Workload

    except asyncio.CancelledError:
        logger.info("Main loop cancelled.")


def handle_signal(sig_name):
    """
    Signal handler that sets the shutdown event to gracefully terminate the program.

    Args:
        sig_name (str): Name of the signal received (e.g., 'SIGINT', 'SIGTERM').
    """
    logger.info(f"Received signal {sig_name}, initiating shutdown...")
    if not shutdown_event.is_set():
        shutdown_event.set()

def setup_signal_handlers():
    """
    Registers signal handlers for SIGINT and SIGTERM to allow graceful shutdown.
    """
    logger.info("Setting up signal handlers")
    loop = asyncio.get_running_loop()
    loop.add_signal_handler(signal.SIGINT, handle_signal, "SIGINT")
    loop.add_signal_handler(signal.SIGTERM, handle_signal, "SIGTERM")


async def main():
    """
    Main entry point of the application. Handles setup, main loop execution,
    and graceful shutdown.
    """
    logger.info("Starting main function")
    setup_signal_handlers()
    await setup()

    try:
        await main_loop()
    finally:
        logger.info("Shutdown triggered")
        shutdown_event.set()
        for task in background_tasks:
            logger.info(f"Cancelling task: {task.get_name()}")
            task.cancel()
        await asyncio.gather(*background_tasks, return_exceptions=True)
        logger.info("Shutdown complete")


if __name__ == "__main__":
    try:
        asyncio.run(main())
    except Exception as e:
        logger.critical(f"Unhandled Exception: {e}")
        logger.error(traceback.format_exc())
    finally:
        logger.info("Main function terminated")
