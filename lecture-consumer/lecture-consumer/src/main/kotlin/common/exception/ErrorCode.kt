package common.exception

enum class ErrorCode(
    override val code: Int,
    override var message: String
) : CodeInterface {
    FAILED_TO_CREATE_MONGO_CONFIG(-1, "Failed to create MONGO config"),
    FAILED_TO_FIND_TOPIC_HANDLER(-2, "Failed to find topic handler"),
    FAILED_TO_FIND_MONGO_TEMPLATE(-3, "Failed to find mongo template"),
}