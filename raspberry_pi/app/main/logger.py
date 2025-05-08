# logger
import os
import logging
from logging.handlers import RotatingFileHandler

import inspect

def setup_logger(name: str = None, level=logging.INFO) -> logging.Logger:
    """
    Sets up and returns a configured logger with console and rotating file output.
    If no name is provided, uses the name of the calling module.
    """
    if name is None:
        frame = inspect.stack()[1]
        module = inspect.getmodule(frame[0])
        name = module.__name__ if module else "default"

    formatter = logging.Formatter(
        " %(asctime)s | %(levelname)s |%(lineno)d | %(name)s | %(message)s"
    )
    logger = logging.getLogger(name)
    logger.setLevel(level)
    logging.basicConfig(level=logging.WARNING)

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

    return logger

