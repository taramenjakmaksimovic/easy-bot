package com.example.easybot.viewmodel

import com.example.easybot.domain.model.MessageModel
import com.example.easybot.domain.repository.ChatRepository
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class FakeChatRepository : ChatRepository {
    var shouldReturnError = false
    var responseMessage = "Hello! How can I help you today?"

    override suspend fun sendMessage(
        messages: List<MessageModel>,
        question: String): String {
        if (shouldReturnError){
            throw RuntimeException("Network response failed.")
        }
        return responseMessage
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest : BehaviorSpec({

    val testDispatcher = UnconfinedTestDispatcher()
    lateinit var repository: FakeChatRepository
    lateinit var viewModel: ChatViewModel

    beforeSpec {
        Dispatchers.setMain(testDispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    beforeTest {
        repository = FakeChatRepository()
        viewModel = ChatViewModel(repository)
    }

    given("A ChatViewModel") {

        `when`("Initialized") {
            then("initial message list should be empty and isSending should be false") {
                viewModel.messageList.shouldBeEmpty()
                viewModel.isSending.shouldBeFalse()
            }
        }

        `when`("SendMessage is called with an empty question"){
            then("it should not modify message list or toggle isSending"){
                viewModel.sendMessage("")
                viewModel.messageList.shouldBeEmpty()
                viewModel.isSending.shouldBeFalse()
            }
        }

        `when`("Message is called with a blank string"){
            then("it should ignore the request"){
                viewModel.sendMessage("   ")
                viewModel.messageList.shouldBeEmpty()
                viewModel.isSending.shouldBeFalse()
            }
        }

        `when`("sendMessage is called with a valid question"){
            then("it should append user question and repository response to messageList"){
                viewModel.sendMessage(question = "Hello")
                viewModel.messageList.shouldHaveSize(2)

                val userMessage = viewModel.messageList[0]
                userMessage.message shouldBe "Hello"
                userMessage.role shouldBe "user"

                val modelMessage = viewModel.messageList[1]
                modelMessage.message shouldBe "Hello! How can I help you today?"
                modelMessage.role shouldBe "model"

                viewModel.isSending.shouldBeFalse()
            }
        }

        `when`("The repository throws an exception during sendMessage"){
            then("it should catch an exception and send an error message"){
                repository.shouldReturnError = true
                viewModel.sendMessage(question = "Do unicorns exist?")
                viewModel.messageList.shouldHaveSize(2)

                val userMessage = viewModel.messageList[0]
                userMessage.message shouldBe "Do unicorns exist?"
                userMessage.role shouldBe "user"

                val errorMessage = viewModel.messageList[1]
                errorMessage.message.shouldStartWith("Error: Network response failed")
                errorMessage.role shouldBe "model"

                viewModel.isSending.shouldBeFalse()
            }
        }
    }
})
