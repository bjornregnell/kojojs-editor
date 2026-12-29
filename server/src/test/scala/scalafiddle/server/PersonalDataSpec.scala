package scalafiddle.server

import org.apache.pekko.actor.{Actor, ActorSystem, Props}
import play.silhouette.api.LoginInfo
import play.silhouette.impl.providers.CommonSocialProfile
import org.scalatest.BeforeAndAfterAll
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import scala.concurrent.Await
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration._
import scala.util.Success
import scalafiddle.server.models.User
import scalafiddle.server.models.services.UserServiceImpl

/** What is stored about a user who logs in, and what is shown to whom. */
class PersonalDataSpec extends AnyFlatSpec with Matchers with BeforeAndAfterAll {
  val system = ActorSystem("personal-data")

  override def afterAll(): Unit = Await.result(system.terminate(), 15.seconds)

  @volatile var stored: Option[User] = None
  val persistence = system.actorOf(Props(new Actor {
    def receive = { case AddUser(u) => stored = Some(u); sender() ! Success(u) }
  }))

  val picture = "https://avatars.githubusercontent.com/u/42?v=4"
  val profile = CommonSocialProfile(LoginInfo("github", "42"), None, None, Some("Test User"), Some("t@example.com"), Some(picture))

  "A log in" should "store neither the mail address nor the address of the picture" in {
    Await.result(new UserServiceImpl(persistence, null).save(profile), 15.seconds)
    val user = stored.get
    user.loginInfo shouldBe profile.loginInfo
    user.fullName shouldBe Some("Test User")
    user.email shouldBe None
    user.avatarURL shouldBe None
  }

  "Users" should "see their own picture" in {
    new ApiService(persistence, stored, Nil).userInfo().avatarUrl shouldBe Some(picture)
  }

  "Others" should "see the author's name but no picture, also when an address is stored since before" in {
    val author = stored.get.copy(avatarURL = Some(picture)).asAuthor
    author.name shouldBe "Test User"
    author.avatarUrl shouldBe None
    author.loggedIn shouldBe false
  }
}
