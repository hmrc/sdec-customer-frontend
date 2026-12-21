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

package uk.gov.hmrc.sdeccustomerfrontend.config

import play.api.inject.{Binding, Module as AppModule}
import play.api.{Configuration, Environment}
import uk.gov.hmrc.sdeccustomerfrontend.controllers.actions.{DataRequiredAction, DataRequiredActionImpl, DataRetrievalAction, DataRetrievalActionImpl, IdentifyExternalUser, IdentifyExternalUserAction}
import uk.gov.hmrc.sdeccustomerfrontend.repositories.{SessionRepository, SessionRepositoryAlgebra}
import uk.gov.hmrc.sdeccustomerfrontend.services.{ThreadAccessService, ThreadAccessServiceAlgebra, ThreadService, ThreadServiceAlgebra}

import java.time.Clock

class Module extends AppModule {

  override def bindings(environment: Environment, configuration: Configuration): Seq[Binding[?]] =
    Seq(
      bind[Clock].toInstance(Clock.systemDefaultZone),
      bind[IdentifyExternalUser].to[IdentifyExternalUserAction],
      bind[ThreadAccessServiceAlgebra].to[ThreadAccessService],
      bind[ThreadServiceAlgebra].to[ThreadService],
      bind[DataRetrievalAction].to[DataRetrievalActionImpl],
      bind[DataRequiredAction].to[DataRequiredActionImpl],
      bind[SessionRepositoryAlgebra].to[SessionRepository]
    )

}
