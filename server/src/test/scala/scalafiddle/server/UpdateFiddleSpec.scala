package scalafiddle.server

import org.apache.pekko.actor.{ActorSystem, Props}
import org.apache.pekko.pattern.ask
import play.silhouette.api.LoginInfo
import com.typesafe.config.ConfigFactory
import org.scalatest.BeforeAndAfterAll
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import play.api.Configuration
import slick.basic.DatabaseConfig
import slick.jdbc.JdbcProfile

import scala.concurrent.duration._
import scala.concurrent.{Await, Future}
import scala.util.Try
import scalafiddle.server.dao.FiddleDAL
import scalafiddle.server.models.User
import scalafiddle.shared.{FiddleData, FiddleId, UserInfo}

/** Who may update a saved fiddle, through ApiService and Persistence with an in-memory database. */
class UpdateFiddleSpec extends AnyFlatSpec with Matchers with BeforeAndAfterAll {
  // Persistence looks up the database in the global configuration, so use its in-memory profile
  val config = ConfigFactory.parseString("""scalafiddle.dbConfig = "h2"""").withFallback(ConfigFactory.load())
  val system = ActorSystem("test", ConfigFactory.load())
  import system.dispatcher

  def await[T](f: Future[T]): T = Await.result(f, 15.seconds)

  override def beforeAll(): Unit = {
    val db  = DatabaseConfig.forConfig[JdbcProfile]("h2", config)
    val dal = new FiddleDAL(db.profile)
    import dal.driver.api._
    await(db.db.run(dal.fiddles.schema.create))
  }
  override def afterAll(): Unit = await(system.terminate())

  lazy val persistence = system.actorOf(Props(new Persistence(Configuration(config))))

  def user(id: String) = User(id, LoginInfo("github", id), None, None, Some(id), None, None, activated = true)
  def api(u: Option[User]) = new ApiService(persistence, u, Nil)
  def data(author: Option[String]) =
    FiddleData("n", "", "code", Nil, Nil, "2.12", author.map(a => UserInfo(a, a, None, loggedIn = true)))
  def saved(by: Option[User]): FiddleId = await(api(by).save(data(None))).toOption.get

  val (anna, bo) = (Some(user("anna")), Some(user("bo")))

  "The owner" should "be able to update" in {
    val id = saved(anna).id
    await(api(anna).update(data(Some("anna")), id)) shouldBe Right(FiddleId(id, 1))
  }

  "An anonymous fiddle" should "be updatable by anyone, as before" in {
    val id = saved(None).id
    await(api(None).update(data(None), id)) shouldBe Right(FiddleId(id, 1))
    await(api(bo).update(data(None), id)) shouldBe Right(FiddleId(id, 2))
  }

  "Someone else" should "not be able to update, whatever author the request states" in {
    val id = saved(anna).id
    for (who <- Seq(bo, None); author <- Seq(None, Some("anna"), Some("bo")))
      await(api(who).update(data(author), id)) shouldBe Left("Not allowed to update fiddle")
    await(api(anna).update(data(Some("anna")), id)) shouldBe Right(FiddleId(id, 1))
  }

  "A fork" should "have its own id and point to the original" in {
    val id   = saved(anna).id
    val fork = await(api(bo).fork(data(None), id, 0)).toOption.get
    fork.id should not be id
    val stored = await(persistence.ask(FindFiddle(fork.id, 0))(15.seconds).mapTo[Try[dao.Fiddle]]).get
    stored.parent shouldBe Some(s"$id/0")
    stored.user shouldBe "bo"
  }

  "An unknown fiddle" should "give an error" in {
    await(api(anna).update(data(None), "missing")).isLeft shouldBe true
  }
}
