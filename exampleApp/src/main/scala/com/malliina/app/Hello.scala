package com.malliina.app

import cats.effect.{IO, IOApp}

object Hello extends IOApp.Simple:
  override def run: IO[Unit] =
    Client().download().void
