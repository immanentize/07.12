data class Contact(
    val id: Int,
    val name: String,
    val phone: String,
    val email: String,
    val group: String,
    val notes: String = ""
)

data class ContactGroup(
    val name: String,
    val description: String
)