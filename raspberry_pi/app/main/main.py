import os
import asyncio
import logging
import signal
import traceback
from logging.handlers import RotatingFileHandler


def setup_logger(name: str = "groovetrail", level=logging.INFO) -> logging.Logger:
    """
    Sets up and returns a configured logger with console and rotating file output.
    Creates a 'logs' directory if it doesn't exist.

    Args:
        name (str): Name of the logger.
        level (int): Logging level (e.g., logging.DEBUG).

    Returns:
        logging.Logger: Configured logger instance.
    """
    
    formatter = logging.Formatter(
        " %(asctime)s | %(levelname)s |%(lineno)d | %(name)s | %(message)s"
    )
    logger = logging.getLogger(name)
    logger.setLevel(level)

    if not logger.handlers:
        console_handler = logging.StreamHandler()
        console_handler.setFormatter(formatter)
        logger.addHandler(console_handler)

        os.makedirs("logs", exist_ok=True)
        file_handler = RotatingFileHandler(
            "logs/groovetrail.log",
            maxBytes=1_000_000,
            backupCount=3,
            encoding="utf-8"
        )
        file_handler.setFormatter(formatter)
        logger.addHandler(file_handler)
        logger.propagate = False

    logger.info("Logger initialized")
    return logger

logger = setup_logger(level=logging.DEBUG)
shutdown_event = asyncio.Event()
background_tasks = list()


async def example_background_task1():
    logger.info("Background task 1 started")
    while not shutdown_event.is_set():
        await asyncio.sleep(1)
        logger.info("Background task 1 running...")

async def setup():
    """
    Performs initial async setup logic (e.g. loading BLE, REST, etc.).
    This runs once before the main loop starts.
    """

    backgroundtask1 =  asyncio.create_task(example_background_task1())

    logger.info("Running setup()")
    await asyncio.sleep(0.1)

async def example_work1():
    logger.info("work1")

async def example_work2():
    logger.info("work2")

async def example_work3():
    logger.info("work3")


async def main_loop():
    """
    The main application loop that runs until shutdown is triggered.
    Simulates periodic work and handles cancellation gracefully.
    """
    logger.info("Starting main loop")
    try:
        while not shutdown_event.is_set():

            await example_work1()
            await example_work2()
            await example_work3()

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
