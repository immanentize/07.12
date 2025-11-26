fun main() {
    val contactManager = ContactManager()

    while (true) {
        println("\n=== КОНТАКТЫ ===")
        println("1. Все контакты")
        println("2. Добавить контакт")
        println("3. Поиск контакта")
        println("4. Управление группами")
        println("5. Экспорт группы")
        println("6. Импорт контактов")
        println("0. Выход")
        print("Выберите действие: ")

        when (readln().toIntOrNull()) {
            1 -> contactManager.showAllContacts()
            2 -> contactManager.addContact()
            3 -> contactManager.findContacts()
            4 -> contactManager.manageGroups()
            5 -> contactManager.exportGroup()
            6 -> contactManager.importContacts()
            0 -> {
                println("До свидания!")
                return
            }
            else -> println("Некорректный выбор, попробуйте снова")
        }

        println("\nНажмите Enter для продолжения...")
        readln()
    }
}