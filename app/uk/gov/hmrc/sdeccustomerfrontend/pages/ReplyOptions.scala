package uk.gov.hmrc.sdeccustomerfrontend.pages

import play.api.libs.json.JsPath

case object ReplyOptions extends QuestionPage[RecipientDetails] {
  override def path: JsPath = JsPath \ "recipientDetails"
  
}
