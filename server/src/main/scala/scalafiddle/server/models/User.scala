package scalafiddle.server.models

import com.mohiva.play.silhouette.api.{Identity, LoginInfo}

import scalafiddle.shared.UserInfo

/**
  * The user object.
  *
  * @param userID The unique ID of the user.
  * @param loginInfo The linked login info.
  * @param firstName Maybe the first name of the authenticated user.
  * @param lastName Maybe the last name of the authenticated user.
  * @param fullName Maybe the full name of the authenticated user.
  * @param email Not stored for new users.
  * @param avatarURL Not stored for new users, see `avatar`.
  * @param activated Indicates that the user has activated its registration.
  */
case class User(userID: String,
                loginInfo: LoginInfo,
                firstName: Option[String],
                lastName: Option[String],
                fullName: Option[String],
                email: Option[String],
                avatarURL: Option[String],
                activated: Boolean)
    extends Identity {

  /** The user's picture, found from the login. Only for showing users their own. */
  def avatar: Option[String] =
    if (loginInfo.providerID == "github") Some(s"https://avatars.githubusercontent.com/u/${loginInfo.providerKey}?v=4") else None

  /** What others may see of the author of a fiddle. No picture, since fetching it tells GitHub who is reading. */
  def asAuthor: UserInfo = UserInfo(userID, name.getOrElse("Anonymous"), None, loggedIn = false)

  /**
    * Tries to construct a name.
    *
    * @return Maybe a name.
    */
  def name = fullName.orElse {
    firstName -> lastName match {
      case (Some(f), Some(l)) => Some(f + " " + l)
      case (Some(f), None)    => Some(f)
      case (None, Some(l))    => Some(l)
      case _                  => None
    }
  }
}
