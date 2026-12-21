/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.sdeccustomerfrontend.infrastructure

import jakarta.inject.Inject
import play.api.mvc.*
import uk.gov.hmrc.sdeccustomerfrontend.controllers.actions.{DataRequiredAction, DataRetrievalAction, IdentifyExternalUser}
import uk.gov.hmrc.sdeccustomerfrontend.fixtures.ExternalUserFixtures
import uk.gov.hmrc.sdeccustomerfrontend.models.ExternalUser
import uk.gov.hmrc.sdeccustomerfrontend.models.requests.DataRequest
import uk.gov.hmrc.sdeccustomerfrontend.models.requests.IdentifierRequest.identifierRequest

import scala.concurrent.{ExecutionContext, Future}

class TestIdentifyExternalUser @Inject() (
  externalUser:        ExternalUser,
  dataRetrievalAction: DataRetrievalAction,
  dataRequiredAction:  DataRequiredAction,
  actionBuilder:       DefaultActionBuilder
) extends IdentifyExternalUser {

  override def authoriseExternalUser(
    action: (ExternalUser, Request[AnyContent]) => Future[Result]
  ): Action[AnyContent] = actionBuilder.async { request =>
    action(ExternalUserFixtures.externalUser, request)

  }

  override def authoriseExternalUserWithData(
    action: (ExternalUser, DataRequest[AnyContent]) => Future[Result]
  )(using ec: ExecutionContext): Action[AnyContent] =

    authoriseExternalUser { (externalUser, request) =>
      val idRequest = identifierRequest(user = externalUser, request = request)

      for {
        optionalDataRequest <- dataRetrievalAction.retrieve(idRequest)
        refinedRequest      <- dataRequiredAction.requireData(optionalDataRequest)
        result              <- refinedRequest match {
                    case Left(result)       => Future.successful(result)
                    case Right(dataRequest) => action(externalUser, dataRequest)
                  }
      } yield result
    }

}
