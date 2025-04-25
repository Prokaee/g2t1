import os
import logging
from logging.handlers import RotatingFileHandler

def setup_logger(name: str = "groovetrail", level=logging.INFO) -> logging.Logger:
    """
    Sets up and returns a configured logger with console and rotating file output.
    """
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

logger = setup_logger(level=logging.DEBUG)
