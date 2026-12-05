package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object KaznuSeedData {
    val staffMembers: List<StaffMember> = listOf(
        StaffMember(
            id = "ahmetov",
            fullDisplay = "Ахметов А. — Инженер АХО",
            shortName = "Ахметов А.",
            position = "Инженер АХО"
        ),
        StaffMember(
            id = "nurgaliev",
            fullDisplay = "Нургалиев Б. — ИТ-специалист",
            shortName = "Нургалиев Б.",
            position = "ИТ-специалист"
        ),
        StaffMember(
            id = "sarsenova",
            fullDisplay = "Сарсенова Д. — Отдел развития кампуса",
            shortName = "Сарсенова Д.",
            position = "Отдел развития кампуса"
        )
    )

    val campusLocations: List<String> = listOf(
        "ГУК, ауд. 215",
        "Библиотека им. аль-Фараби, 2 этаж",
        "Корпус Мехмат / ФИТ, 1 этаж",
        "Физико-технический факультет, ауд. 308",
        "ГУК, конференц-зал 401",
        "Дворец студентов им. У. Джолдасбекова",
        "Общежитие №14, читальная комната"
    )

    val demoAccounts: List<DemoAccount> = listOf(
        DemoAccount(
            email = "student@kaznu.kz",
            password = "123456",
            fullName = "Сатова Айгерим Маратовна",
            department = "Факультет информационных технологий, 3 курс",
            role = UserRole.USER
        ),
        DemoAccount(
            email = "admin@kaznu.kz",
            password = "123456",
            fullName = "Касымов Ерлан Талгатович",
            department = "Центр качества и Kaizen КазНУ",
            role = UserRole.ADMIN
        ),
        DemoAccount(
            email = "ahmetov@kaznu.kz",
            password = "123456",
            fullName = "Ахметов А. — Инженер АХО",
            department = "Административно-хозяйственный отдел",
            role = UserRole.STAFF,
            staffMemberId = "ahmetov"
        ),
        DemoAccount(
            email = "nurgaliev@kaznu.kz",
            password = "123456",
            fullName = "Нургалиев Б. — ИТ-специалист",
            department = "Департамент цифровизации и ИТ",
            role = UserRole.STAFF,
            staffMemberId = "nurgaliev"
        ),
        DemoAccount(
            email = "sarsenova@kaznu.kz",
            password = "123456",
            fullName = "Сарсенова Д. — Отдел развития кампуса",
            department = "Отдел развития кампуса КазНУ",
            role = UserRole.STAFF,
            staffMemberId = "sarsenova"
        )
    )

    fun formatTimestamp(epochMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("ru"))
        return sdf.format(Date(epochMs))
    }

    fun formatDateOnly(epochMs: Long): String {
        if (epochMs <= 0L) return "Не задан"
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.forLanguageTag("ru"))
        return sdf.format(Date(epochMs))
    }

    fun buildDemoTickets(
        studentUid: String = "demo_student_uid",
        studentName: String = "Сатова Айгерим Маратовна",
        nowMs: Long = System.currentTimeMillis()
    ): List<KaizenTicket> {
        val dayMs = 86_400_000L
        return listOf(
            KaizenTicket(
                id = "kz_demo_001",
                ticketNumber = "KZ-001",
                type = TicketType.PROBLEM.name,
                title = "Неисправный проектор в ауд. 215",
                category = TicketCategory.EQUIPMENT.labelRu,
                description = "Проектор Epson в потоковой аудитории 215 отключается через 5 минут работы и мигает индикатор перегрева.",
                location = "ГУК, ауд. 215",
                proposedSolution = "Прочистить пылевой фильтр и заменить ламповый модуль.",
                expectedEffect = "",
                photoUri = "drawable:projector",
                status = TicketStatus.ASSIGNED.name,
                priority = TicketPriority.HIGH.name,
                authorId = studentUid,
                authorName = studentName,
                executorId = "ahmetov",
                executorName = "Ахметов А. — Инженер АХО",
                executorUid = "demo_staff_ahmetov",
                deadlineEpochMs = nowMs + 2 * dayMs,
                adminComment = "Подготовить к утренней лекции. Проверить кабель HDMI.",
                historyLog = listOf(
                    "01.12.2026 09:15 — Заявка KZ-001 создана ($studentName)",
                    "01.12.2026 10:05 — Приоритет: Высокий; Назначен исполнитель: Ахметов А."
                ),
                displayDateTime = "01.12.2026 09:15"
            ),
            KaizenTicket(
                id = "kz_demo_002",
                ticketNumber = "KZ-002",
                type = TicketType.KAIZEN.name,
                title = "QR-коды с расписанием у аудиторий",
                category = TicketCategory.CLASSROOMS.labelRu,
                description = "У многих дверей корпусов бумажное расписание быстро устаревает при переносе пар. Студенты тратят время на поиск свободных аудиторий.",
                location = "Корпус Мехмат / ФИТ, 1–3 этажи",
                proposedSolution = "Разместить брендированные акриловые таблички КазНУ с динамическим QR-кодом, ведущим на актуальное расписание аудитории.",
                expectedEffect = "Сокращение опозданий на 25% и снижение нагрузки на методистов деканата.",
                photoUri = "drawable:qr",
                status = TicketStatus.CLOSED.name,
                priority = TicketPriority.MEDIUM.name,
                authorId = studentUid,
                authorName = studentName,
                executorId = "sarsenova",
                executorName = "Сарсенова Д. — Отдел развития кампуса",
                executorUid = "demo_staff_sarsenova",
                deadlineEpochMs = nowMs - 3 * dayMs,
                adminComment = "Высокий эффект при минимальных затратах. Одобрено и масштабировано.",
                executorReport = "Смонтировано 38 табличек с QR-кодами на 1–3 этажах корпуса Мехмат/ФИТ.",
                beforePhotoUri = "drawable:qr",
                afterPhotoUri = "drawable:qr",
                rating = 5L,
                ratingComment = "Очень удобно проверять расписание прямо перед входом в аудиторию!",
                historyLog = listOf(
                    "25.11.2026 11:20 — Kaizen-инициатива KZ-002 подана",
                    "26.11.2026 14:00 — Одобрено администратором КазНУ",
                    "29.11.2026 17:30 — Внедрено (Сарсенова Д.)",
                    "30.11.2026 10:15 — Подтверждено автором, оценка 5/5"
                ),
                displayDateTime = "25.11.2026 11:20"
            ),
            KaizenTicket(
                id = "kz_demo_003",
                ticketNumber = "KZ-003",
                type = TicketType.PROBLEM.name,
                title = "Нестабильный Wi-Fi в библиотеке им. аль-Фараби",
                category = TicketCategory.WIFI_IT.labelRu,
                description = "В вечерние часы (после 16:00) в большом читальном зале на 2 этаже падает скорость Wi-Fi KazNU-Student при подключении более 40 ноутбуков.",
                location = "Библиотека им. аль-Фараби, 2 этаж",
                proposedSolution = "Установить дополнительную точку доступа Wi-Fi 6 и распределить каналы.",
                expectedEffect = "",
                photoUri = "drawable:library",
                status = TicketStatus.IN_PROGRESS.name,
                priority = TicketPriority.CRITICAL.name,
                authorId = studentUid,
                authorName = studentName,
                executorId = "nurgaliev",
                executorName = "Нургалиев Б. — ИТ-специалист",
                executorUid = "demo_staff_nurgaliev",
                deadlineEpochMs = nowMs - dayMs, // Специально просроченный срок для KPI-демонстрации
                delayReason = "Ожидается поставка двухдиапазонной точки доступа со склада ДЦиТ.",
                adminComment = "Критический приоритет: сессия и подготовка дипломных проектов.",
                historyLog = listOf(
                    "28.11.2026 16:40 — Заявка KZ-003 зарегистрирована",
                    "29.11.2026 09:00 — Назначен Нургалиев Б., срок 02.12.2026",
                    "30.11.2026 11:10 — Принята в работу, зафиксирована причина задержки"
                ),
                displayDateTime = "28.11.2026 16:40"
            ),
            KaizenTicket(
                id = "kz_demo_004",
                ticketNumber = "KZ-004",
                type = TicketType.PROBLEM.name,
                title = "Неисправен доводчик двери в коворкинге",
                category = TicketCategory.CAMPUS_INFRA.labelRu,
                description = "Входная стеклянная дверь в студенческий коворкинг не закрывается до конца, из-за чего в помещении сквозняк.",
                location = "Корпус ФИТ, коворкинг 1 этаж",
                proposedSolution = "Отрегулировать гидравлический доводчик или заменить крепёжную тягу.",
                expectedEffect = "",
                photoUri = "drawable:library",
                status = TicketStatus.ON_VERIFICATION.name,
                priority = TicketPriority.MEDIUM.name,
                authorId = studentUid,
                authorName = studentName,
                executorId = "ahmetov",
                executorName = "Ахметов А. — Инженер АХО",
                executorUid = "demo_staff_ahmetov",
                deadlineEpochMs = nowMs + dayMs,
                executorReport = "Заменена тяга доводчика, выполнена регулировка плавности хода двери и утеплён контур.",
                beforePhotoUri = "drawable:projector",
                afterPhotoUri = "drawable:qr",
                historyLog = listOf(
                    "30.11.2026 13:20 — Заявка KZ-004 создана",
                    "01.12.2026 09:30 — Принята в работу (Ахметов А.)",
                    "02.12.2026 15:45 — Отправлена на проверку администратору с фотоотчётом"
                ),
                displayDateTime = "30.11.2026 13:20"
            ),
            KaizenTicket(
                id = "kz_demo_005",
                ticketNumber = "KZ-005",
                type = TicketType.PROBLEM.name,
                title = "Мерцание LED-панелей в лаборатории 308",
                category = TicketCategory.CLASSROOMS.labelRu,
                description = "Две потолочные LED-панели над первым рядом столов мерцают и вызывают усталость глаз во время лабораторных работ.",
                location = "Физико-технический факультет, ауд. 308",
                proposedSolution = "Заменить драйверы питания светодиодных светильников.",
                expectedEffect = "",
                photoUri = "drawable:projector",
                status = TicketStatus.COMPLETED.name,
                priority = TicketPriority.HIGH.name,
                authorId = studentUid,
                authorName = studentName,
                executorId = "ahmetov",
                executorName = "Ахметов А. — Инженер АХО",
                executorUid = "demo_staff_ahmetov",
                deadlineEpochMs = nowMs + dayMs,
                adminComment = "Выполнение проверено, свет ровный без пульсаций.",
                executorReport = "Заменены оба драйвера LED-светильников, проверена освещённость люксметром.",
                beforePhotoUri = "drawable:projector",
                afterPhotoUri = "drawable:library",
                historyLog = listOf(
                    "29.11.2026 14:10 — Заявка KZ-005 создана",
                    "30.11.2026 10:00 — Назначен Ахметов А.",
                    "02.12.2026 11:20 — Выполнение подтверждено администратором, ожидается оценка автора"
                ),
                displayDateTime = "29.11.2026 14:10"
            ),
            KaizenTicket(
                id = "kz_demo_006",
                ticketNumber = "KZ-006",
                type = TicketType.KAIZEN.name,
                title = "Энергостанция для зарядки ноутбуков в фойе",
                category = TicketCategory.CAMPUS_INFRA.labelRu,
                description = "В главном фойе Библиотеки не хватает розеток между лекциями для подзарядки ноутбуков и планшетов.",
                location = "Библиотека им. аль-Фараби, холл 1 этажа",
                proposedSolution = "Установить две стойки с блоками Type-C PD и евророзетками с защитой от перенапряжения.",
                expectedEffect = "Увеличение комфорта самостоятельной работы более 300 студентов ежедневно.",
                photoUri = "drawable:library",
                status = TicketStatus.IMPLEMENTING.name,
                priority = TicketPriority.MEDIUM.name,
                authorId = studentUid,
                authorName = studentName,
                executorId = "sarsenova",
                executorName = "Сарсенова Д. — Отдел развития кампуса",
                executorUid = "demo_staff_sarsenova",
                deadlineEpochMs = nowMs + 4 * dayMs,
                adminComment = "Инициатива одобрена. Согласовано с энергослужбой кампуса.",
                historyLog = listOf(
                    "27.11.2026 12:00 — Инициатива KZ-006 подана",
                    "28.11.2026 16:00 — Одобрена и запланирована на декабрь",
                    "01.12.2026 10:30 — На этапе внедрения (Сарсенова Д.)"
                ),
                displayDateTime = "27.11.2026 12:00"
            ),
            KaizenTicket(
                id = "kz_demo_007",
                ticketNumber = "KZ-007",
                type = TicketType.KAIZEN.name,
                title = "Единый Telegram/In-App вызов дежурного ИТ-мастера",
                category = TicketCategory.WIFI_IT.labelRu,
                description = "Когда во время пары не работает интерактивная панель или микрофон, преподаватель вынужден идти на кафедру искать техника.",
                location = "Все учебные корпуса КазНУ",
                proposedSolution = "Наклеить на трибуны преподавателя стикеры с номером аудитории и кнопкой быстрого вызова дежурного ИТ-специалиста.",
                expectedEffect = "Снижение времени простоя лекции с 15 минут до 3 минут.",
                photoUri = "drawable:qr",
                status = TicketStatus.NEW.name,
                priority = TicketPriority.MEDIUM.name,
                authorId = studentUid,
                authorName = "Жумабаев Д.К. (Преподаватель)",
                historyLog = listOf(
                    "03.12.2026 08:45 — Новое Kaizen-предложение KZ-007 подано"
                ),
                displayDateTime = "03.12.2026 08:45"
            ),
            KaizenTicket(
                id = "kz_demo_008",
                ticketNumber = "KZ-008",
                type = TicketType.PROBLEM.name,
                title = "Шумит вентиляция в конференц-зале 401",
                category = TicketCategory.EQUIPMENT.labelRu,
                description = "При включении приточной вентиляции в конференц-зале возникает сильный гул, мешающий проведению научных семинаров.",
                location = "ГУК, конференц-зал 401",
                proposedSolution = "Проверить крепление вентиляционного короба и смазать подшипник вентилятора.",
                expectedEffect = "",
                photoUri = "drawable:projector",
                status = TicketStatus.NEW.name,
                priority = TicketPriority.HIGH.name,
                authorId = studentUid,
                authorName = studentName,
                historyLog = listOf(
                    "03.12.2026 09:30 — Новая проблема KZ-008 зарегистрирована"
                ),
                displayDateTime = "03.12.2026 09:30"
            )
        )
    }

    fun buildDemoNotifications(userId: String = "demo_student_uid"): List<AppNotification> = listOf(
        AppNotification(
            id = "notif_1",
            userId = userId,
            ticketNumber = "KZ-005",
            title = "Заявка KZ-005 выполнена — оцените работу",
            message = "Освещение в ауд. 308 (Физтех) восстановлено. Пожалуйста, подтвердите закрытие и поставьте оценку.",
            readFlag = false,
            displayTime = "02.12 11:25"
        ),
        AppNotification(
            id = "notif_2",
            userId = userId,
            ticketNumber = "KZ-001",
            title = "Назначен исполнитель по KZ-001",
            message = "Ахметов А. (Инженер АХО) назначен на ремонт проектора в ауд. 215 (ГУК).",
            readFlag = false,
            displayTime = "01.12 10:05"
        ),
        AppNotification(
            id = "notif_3",
            userId = userId,
            ticketNumber = "KZ-006",
            title = "Инициатива KZ-006 на этапе внедрения",
            message = "Отдел развития кампуса приступил к монтажу зарядной станции в Библиотеке им. аль-Фараби.",
            readFlag = true,
            displayTime = "01.12 10:30"
        )
    )
}
