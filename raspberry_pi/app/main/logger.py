import os
import logging
from logging.handlers import RotatingFileHandler
import inspect

_logger_initialized = False

def setup_logger(name: str = None, level=logging.INFO) -> logging.Logger:
    """
    Sets up and returns a global logger instance named 'groovetrail'.

    On its first call, this function initializes the logger with a console handler
    and a rotating file handler. Subsequent calls will return the already
    configured logger instance. The file logger writes to 'logs/groovetrail.log'
    with rotation.

    If 'name' is not provided, it attempts to infer a module name for more
    specific (though currently unused for logger naming) context, defaulting to "default".
    However, the actual logger returned is always the 'groovetrail' logger.

    Args:
        name: An optional name, primarily used for context if no specific logger
              name was intended. The function currently always uses 'groovetrail'
              as the logger name.
        level: The logging level to set for the logger (e.g., logging.INFO,
               logging.DEBUG). Defaults to logging.INFO.

    Returns:
        The configured 'groovetrail' logging.Logger instance.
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