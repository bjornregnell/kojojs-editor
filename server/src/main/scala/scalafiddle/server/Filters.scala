package scalafiddle.server

import javax.inject.Inject

import akka.stream.Materializer
import play.api.http.DefaultHttpFilters
import play.filters.cors.CORSFilter
import play.filters.gzip.GzipFilter
import play.api.mvc.{Filter, RequestHeader, Result}

import scala.concurrent.{ExecutionContext, Future}

class Filters @Inject()(corsFilter: CORSFilter, gzipFilter: GzipFilter, assetsFilter: AssetsFilter)
    extends DefaultHttpFilters(corsFilter, gzipFilter, assetsFilter)

/** The result frame has an origin of its own, so its programs may only read our (public) assets if we say so. */
class AssetsFilter @Inject()(implicit val mat: Materializer, ec: ExecutionContext) extends Filter {
  def apply(next: RequestHeader => Future[Result])(request: RequestHeader): Future[Result] =
    next(request).map { result =>
      if (request.path.startsWith("/assets/")) result.withHeaders("Access-Control-Allow-Origin" -> "*") else result
    }
}
