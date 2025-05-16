import os
import logging
from logging.handlers import RotatingFileHandler
import inspect

_logger_initialized = False

def setup_logger(name: str = None, level=logging.INFO) -> logging.Logger:
    """
    Gibt immer denselben globalen Logger zurück.
    Erstellt bei erstmaligem Aufruf den RotatingFileHandler.
    """
    global _logger_initialized

    if name is None:
        frame = inspect.stack()[1]
        module = inspect.getmodule(frame[0])
        name = module.__name__ if module else "default"

    logger = logging.getLogger("groovetrail")  
    logger.setLevel(level)

    if not _logger_initialized:
        formatter = logging.Formatter(
        " %(asctime)s | %(levelname)s | %(filename)s:%(lineno)d | %(name)s | %(message)s"
        )

        console_handler = logging.StreamHandler()
        console_handler.setFormatter(formatter)
        logger.addHandler(console_handler)

        os.makedirs("logs", exist_ok=True)
        file_handler = RotatingFileHandler(
            "logs/groovetrail.log", maxBytes=1_000_000, backupCount=3, encoding="utf-8"
        )
        file_handler.setFormatter(formatter)
        logger.addHandler(file_handler)

        _logger_initialized = True

    return logger
