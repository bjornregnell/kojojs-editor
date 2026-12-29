package scalafiddle.server.accounts

import play.api.{Configuration, Logger}

/** `scalafiddle.accounts` in the configuration, where each setting is explained. */
case class AccountSettings(
    enabled: Boolean,
    requireHttps: Boolean = true,
    admins: Set[String] = Set.empty,
    contact: String = "",
    responsible: String = "",
    unusedDays: Int = 400,
    failuresPerName: Int = 10,
    failuresPerAddress: Int = 200,
    newPerAddress: Int = 200,
    newInTotal: Int = 1000
)

object AccountSettings {
  private val log = Logger(getClass)

  def apply(config: Configuration): AccountSettings = {
    val c            = config.get[Configuration]("scalafiddle.accounts")
    val requireHttps = c.get[Boolean]("requireHttps")
    val asked        = c.get[Boolean]("enabled")
    // without it the browser would send the log in cookie over http too
    val safe = !requireHttps || config.get[Boolean]("silhouette.authenticator.secureCookie")
    if (asked && !safe) log.error("scalafiddle.accounts stays off: it needs silhouette.authenticator.secureCookie = true")
    AccountSettings(
      enabled = asked && safe,
      requireHttps = requireHttps,
      admins = c.get[Seq[String]]("admins").toSet,
      contact = c.get[String]("contact"),
      responsible = c.get[String]("responsible"),
      unusedDays = c.get[Int]("unusedDays"),
      failuresPerName = c.get[Int]("limits.failuresPerName"),
      failuresPerAddress = c.get[Int]("limits.failuresPerAddress"),
      newPerAddress = c.get[Int]("limits.newPerAddress"),
      newInTotal = c.get[Int]("limits.newInTotal")
    )
  }
}
