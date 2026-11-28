package com.malliina.util

import org.slf4j.Logger

class Slf4jLog(log: Logger) extends Log:
  override def debug(msg: String): Unit = log.debug(msg)
  override def debug(msg: String, t: Throwable): Unit = log.debug(msg, t)
  override def info(msg: String): Unit = log.info(msg)
  override def info(msg: String, t: Throwable): Unit = log.info(msg, t)
  override def warn(msg: String): Unit = log.warn(msg)
  override def warn(msg: String, t: Throwable): Unit = log.warn(msg, t)
  override def error(msg: String): Unit = log.error(msg)
  override def error(msg: String, t: Throwable): Unit = log.error(msg, t)
