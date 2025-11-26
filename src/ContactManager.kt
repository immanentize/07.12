import java.io.File

class ContactManager {
    private val contactsFile = File("contacts.txt")
    private val groupsFile = File("groups.txt")
    private var contacts = mutableListOf<Contact>()
    private var groups = mutableListOf<ContactGroup>()
    private var nextContactId = 1

    init {
        loadContacts()
        loadGroups()
    }

    private fun loadContacts() {
        if (!contactsFile.exists()) {
            contactsFile.createNewFile()
            return
        }

        contactsFile.useLines { lines ->
            contacts = lines.mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size == 6) {
                    Contact(
                        id = parts[0].toInt(),
                        name = parts[1],
                        phone = parts[2],
                        email = parts[3],
                        group = parts[4],
                        notes = parts[5]
                    )
                } else null
            }.toMutableList()
        }

        nextContactId = if (contacts.isNotEmpty()) contacts.maxOf { it.id } + 1 else 1
    }

    private fun loadGroups() {
        if (!groupsFile.exists()) {
            groups.addAll(listOf(
                ContactGroup("Друзья", "Близкие друзья и знакомые"),
                ContactGroup("Работа", "Коллеги и деловые контакты"),
                ContactGroup("Семья", "Члены семьи и родственники"),
                ContactGroup("Другое", "Прочие контакты")
            ))
            saveGroups()
            return
        }

        groupsFile.useLines { lines ->
            groups = lines.mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size == 2) {
                    ContactGroup(
                        name = parts[0],
                        description = parts[1]
                    )
                } else null
            }.toMutableList()
        }
    }

    private fun saveContacts() {
        contactsFile.bufferedWriter().use { writer ->
            contacts.forEach { contact ->
                writer.write("${contact.id}|${contact.name}|${contact.phone}|${contact.email}|${contact.group}|${contact.notes}")
                writer.newLine()
            }
        }
    }

    private fun saveGroups() {
        groupsFile.bufferedWriter().use { writer ->
            groups.forEach { group ->
                writer.write("${group.name}|${group.description}")
                writer.newLine()
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".") && email.length > 5
    }

    private fun isValidPhone(phone: String): Boolean {
        return phone.length >= 10 && phone.any { it.isDigit() }
    }

    fun showAllContacts() {
        if (contacts.isEmpty()) {
            println("Список контактов пуст")
            return
        }

        println("\n=== Все контакты ===")
        contacts.forEach { contact ->
            println(contact.name)
            println("   Телефон: ${contact.phone}")
            println("   Email: ${contact.email}")
            println("   Группа: ${contact.group}")
            if (contact.notes.isNotEmpty()) {
                println("   Заметки: ${contact.notes}")
            }
            println("   ID: ${contact.id}")
            println("----------------------------------------")
        }
    }

    fun addContact() {
        println("\n=== Добавление нового контакта ===")

        print("Введите имя: ")
        val name = readln().trim()
        if (name.isEmpty()) {
            println("Имя не может быть пустым!")
            return
        }

        print("Введите телефон: ")
        val phone = readln().trim()
        if (!isValidPhone(phone)) {
            println("Некорректный номер телефона!")
            return
        }

        print("Введите email: ")
        val email = readln().trim()
        if (!isValidEmail(email)) {
            println("Некорректный email!")
            return
        }

        println("Доступные группы:")
        groups.forEachIndexed { index, group ->
            println("${index + 1}. ${group.name} - ${group.description}")
        }
        print("Выберите группу (номер): ")
        val groupInput = readln().toIntOrNull()
        val groupIndex = if (groupInput != null) groupInput - 1 else -1
        val group = if (groupIndex in groups.indices) {
            groups[groupIndex].name
        } else {
            "Друзья"
        }

        print("Введите заметки (необязательно): ")
        val notes = readln().trim()

        val contact = Contact(
            id = nextContactId++,
            name = name,
            phone = phone,
            email = email,
            group = group,
            notes = notes
        )

        contacts.add(contact)
        saveContacts()
        println("Контакт '${contact.name}' успешно добавлен!")
    }

    fun findContacts() {
        println("\n=== Поиск контактов ===")
        println("1. По имени")
        println("2. По телефону")
        println("3. По группе")
        print("Выберите тип поиска: ")

        when (readln().toIntOrNull()) {
            1 -> {
                print("Введите имя для поиска: ")
                val query = readln().trim().lowercase()
                val found = contacts.filter { it.name.lowercase().contains(query) }
                displaySearchResults(found, "по имени '$query'")
            }
            2 -> {
                print("Введите телефон для поиска: ")
                val query = readln().trim()
                val found = contacts.filter { it.phone.contains(query) }
                displaySearchResults(found, "по телефону '$query'")
            }
            3 -> {
                println("Доступные группы:")
                groups.forEachIndexed { index, group ->
                    println("${index + 1}. ${group.name}")
                }
                print("Выберите группу (номер): ")
                val groupInput = readln().toIntOrNull()
                val groupIndex = if (groupInput != null) groupInput - 1 else -1
                if (groupIndex in groups.indices) {
                    val groupName = groups[groupIndex].name
                    val found = contacts.filter { it.group == groupName }
                    displaySearchResults(found, "по группе '$groupName'")
                } else {
                    println("Некорректный выбор группы")
                }
            }
            else -> println("Некорректный выбор")
        }
    }

    private fun displaySearchResults(foundContacts: List<Contact>, searchType: String) {
        if (foundContacts.isEmpty()) {
            println("Контакты $searchType не найдены")
            return
        }

        println("\n=== Результаты поиска $searchType ===")
        foundContacts.forEach { contact ->
            println(contact.name)
            println("   ${contact.phone} | ${contact.email}")
            println("   ${contact.group} | ID: ${contact.id}")
            println("----------------------------------------")
        }
        println("Найдено контактов: ${foundContacts.size}")
    }

    fun manageGroups() {
        while (true) {
            println("\n=== Управление группами ===")
            println("1. Показать все группы")
            println("2. Добавить группу")
            println("3. Удалить группу")
            println("0. Назад")
            print("Выберите действие: ")

            when (readln().toIntOrNull()) {
                1 -> showAllGroups()
                2 -> addGroup()
                3 -> deleteGroup()
                0 -> return
                else -> println("Некорректный выбор")
            }
        }
    }

    private fun showAllGroups() {
        println("\n=== Все группы ===")
        groups.forEachIndexed { index, group ->
            val contactsCount = contacts.count { it.group == group.name }
            println("${index + 1}. ${group.name}")
            println("   ${group.description}")
            println("   Контактов: $contactsCount")
            println("----------------------------------------")
        }
    }

    private fun addGroup() {
        println("\n=== Добавление новой группы ===")

        print("Введите название группы: ")
        val name = readln().trim()
        if (name.isEmpty()) {
            println("Название не может быть пустым!")
            return
        }

        if (groups.any { it.name == name }) {
            println("Группа с таким названием уже существует!")
            return
        }

        print("Введите описание группы: ")
        val description = readln().trim()

        val group = ContactGroup(name, description)
        groups.add(group)
        saveGroups()
        println("Группа '$name' успешно добавлена!")
    }

    private fun deleteGroup() {
        println("\n=== Удаление группы ===")
        showAllGroups()

        if (groups.isEmpty()) return

        print("Введите номер группы для удаления: ")
        val input = readln().toIntOrNull()
        val index = if (input != null) input - 1 else -1

        if (index in groups.indices) {
            val group = groups[index]
            val contactsInGroup = contacts.count { it.group == group.name }

            if (contactsInGroup > 0) {
                println("В группе '${group.name}' есть $contactsInGroup контактов. Удалить нельзя!")
                return
            }

            groups.removeAt(index)
            saveGroups()
            println("Группа '${group.name}' удалена!")
        } else {
            println("Некорректный номер группы")
        }
    }

    fun exportGroup() {
        println("\n=== Экспорт группы ===")
        showAllGroups()

        if (groups.isEmpty()) return

        print("Введите номер группы для экспорта: ")
        val input = readln().toIntOrNull()
        val index = if (input != null) input - 1 else -1

        if (index in groups.indices) {
            val group = groups[index]
            val groupContacts = contacts.filter { it.group == group.name }

            if (groupContacts.isEmpty()) {
                println("В группе '${group.name}' нет контактов для экспорта")
                return
            }

            val exportFile = File("${group.name}_contacts.txt")
            exportFile.bufferedWriter().use { writer ->
                writer.write("=== Контакты группы: ${group.name} ===\n")
                writer.write("Описание: ${group.description}\n")
                writer.write("Всего контактов: ${groupContacts.size}\n\n")

                groupContacts.forEach { contact ->
                    writer.write("${contact.name}\n")
                    writer.write("Телефон: ${contact.phone}\n")
                    writer.write("Email: ${contact.email}\n")
                    if (contact.notes.isNotEmpty()) {
                        writer.write("Заметки: ${contact.notes}\n")
                    }
                    writer.write("---\n")
                }
            }

            println("Контакты группы '${group.name}' экспортированы в файл: ${exportFile.name}")
        } else {
            println("Некорректный номер группы")
        }
    }

    fun importContacts() {
        println("\n=== Импорт контактов ===")
        println("Введите имя файла для импорта: ")
        val filename = readln().trim()

        if (filename.isEmpty()) {
            println("Имя файла не может быть пустым!")
            return
        }

        val importFile = File(filename)
        if (!importFile.exists()) {
            println("Файл '$filename' не найден!")
            return
        }

        var importedCount = 0
        importFile.useLines { lines ->
            lines.forEach { line ->
                val parts = line.split("|")
                if (parts.size == 6) {
                    try {
                        val contact = Contact(
                            id = nextContactId++,
                            name = parts[1],
                            phone = parts[2],
                            email = parts[3],
                            group = parts[4],
                            notes = parts[5]
                        )
                        contacts.add(contact)
                        importedCount++
                    } catch (e: Exception) {
                        // Игнорируем некорректные строки
                    }
                }
            }
        }

        if (importedCount > 0) {
            saveContacts()
            println("Успешно импортировано контактов: $importedCount")
        } else {
            println("Не удалось импортировать контакты. Проверьте формат файла.")
        }
    }
}