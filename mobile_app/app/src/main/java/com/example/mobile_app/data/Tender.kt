package com.example.mobile_app.data

enum class TenderStatus { ACTIVE, SOON_DEADLINE }

enum class TenderKind { TENDER, COMMERCIAL_PURCHASE }

enum class WorkStatus { NONE, DRAFT, SENT, REVIEW, WON, LOST }

enum class NotificationType { NEW_TENDER, DEADLINE, WON }

data class Tender(
    val id: Int,
    val title: String,
    val organization: String,
    val amountRub: Long,
    val deadlineText: String,
    val city: String,
    val category: String,
    val status: TenderStatus,
    val partnerLogo: String,
    val description: String,
    val myStatus: WorkStatus,            // ← новое
    val documents: List<TenderDocument>,
    val kind: TenderKind = TenderKind.TENDER
)

data class TenderDocument(val name: String, val size: String, val type: String)

data class UserProfile(
    val fio: String,
    val email: String,
    val organization: String,
    val sphere: String
)

data class Subscription(
    val id: Int,
    val name: String,
    val criteria: String,
    val enabled: Boolean
)

data class AppNotification(
    val id: Int,
    val title: String,
    val text: String,
    val time: String,
    val type: NotificationType,
    val isRead: Boolean
)

data class MonthPoint(val label: String, val value: Int)
data class CategorySlice(val name: String, val percent: Int)

object MockTenders {
    private val t1 = Tender(
        id = 1,
        title = "Капитальный ремонт административного здания",
        organization = "АО «Городская инфраструктура»",
        amountRub = 12_450_000,
        deadlineText = "до 15 дек.",
        city = "Москва",
        category = "Строительство",
        status = TenderStatus.ACTIVE,
        partnerLogo = "RKLES AI",
        description = "Полный комплекс работ по капитальному ремонту: демонтаж, отделка фасада, замена инженерных сетей, благоустройство территории. Требуется лицензия СРО.",
        myStatus = WorkStatus.REVIEW,
        documents = listOf(
            TenderDocument("Проектная документация.pdf", "2.4 МБ", "PDF"),
            TenderDocument("Техническое задание.docx", "380 КБ", "DOCX")
        )
    )
    private val t2 = Tender(
        id = 2,
        title = "Поставка серверного оборудования и комплектующих",
        organization = "Департамент ИТ",
        amountRub = 8_720_000,
        deadlineText = "до 20 дек.",
        city = "Санкт-Петербург",
        category = "IT и связь",
        status = TenderStatus.SOON_DEADLINE,
        partnerLogo = "RKLES AI",
        description = "Поставка 12 серверных стоек, СХД и сетевого оборудования с монтажом и пусконаладкой. Гарантия 36 месяцев.",
        myStatus = WorkStatus.SENT,
        documents = listOf(
            TenderDocument("Спецификация оборудования.xlsx", "1.1 МБ", "XLSX")
        )
    )
    private val t3 = Tender(
        id = 3,
        title = "Обслуживание систем видеонаблюдения",
        organization = "ГБУ «Безопасный город»",
        amountRub = 3_100_000,
        deadlineText = "до 28 дек.",
        city = "Казань",
        category = "Услуги",
        status = TenderStatus.ACTIVE,
        partnerLogo = "RKLES AI",
        description = "Техническое обслуживание 240 камер на протяжении 12 месяцев, включая выездное реагирование и замену вышедших из строя узлов.",
        myStatus = WorkStatus.WON,
        documents = listOf(
            TenderDocument("ТЗ на обслуживание.pdf", "900 КБ", "PDF")
        )
    )

    private val officeFurniture = Tender(
        id = 4,
        title = "Поставка офисной мебели",
        organization = "ООО «Север Офис»",
        amountRub = 480_000,
        deadlineText = "до 10 дек.",
        city = "Пермь",
        category = "Мебель",
        status = TenderStatus.ACTIVE,
        partnerLogo = "",
        description = "Поставка рабочих столов, кресел и шкафов с доставкой и сборкой.",
        myStatus = WorkStatus.NONE,
        documents = listOf(TenderDocument("Спецификация мебели.pdf", "240 КБ", "PDF")),
        kind = TenderKind.COMMERCIAL_PURCHASE
    )

    private val warehouseCleaning = Tender(
        id = 5,
        title = "Уборка складского комплекса",
        organization = "ООО «Вектор Логистика»",
        amountRub = 760_000,
        deadlineText = "до 16 дек.",
        city = "Тверь",
        category = "Услуги",
        status = TenderStatus.ACTIVE,
        partnerLogo = "",
        description = "Ежедневная уборка складских и административных помещений.",
        myStatus = WorkStatus.NONE,
        documents = listOf(TenderDocument("Перечень помещений.pdf", "310 КБ", "PDF")),
        kind = TenderKind.COMMERCIAL_PURCHASE
    )

    val all: List<Tender> = listOf(t1, officeFurniture, t2, warehouseCleaning, t3)
    val recommended: List<Tender> = listOf(t1, t2)
    val actual: List<Tender> = all

    val subscriptions = listOf(
        Subscription(1, "СРО по строительству (Москва)", "Категория: Строительство · Регион: Москва", true),
        Subscription(2, "Серверное оборудование", "Ключевые слова: сервер, СХД", true),
        Subscription(3, "Медицинские закупки", "Категория: Медицина", false)
    )

    val notifications = listOf(
        AppNotification(1, "Новый тендер по подписке", "«СРО по строительству»: найден объект на 5.2 млн ₽ — подходит под ваши фильтры.", "5 мин назад", NotificationType.NEW_TENDER, false),
        AppNotification(2, "Близкий дедлайн", "«Поставка серверного оборудования» — подать заявку осталось 2 дня.", "1 ч назад", NotificationType.DEADLINE, false),
        AppNotification(3, "Вы победили в тендере", "«Обслуживание систем видеонаблюдения» — протокол подведён, свяжитесь с заказчиком.", "вчера", NotificationType.WON, true),
        AppNotification(4, "Новый тендер по подписке", "«Серверное оборудование»: опубликована закупка Департамента ИТ.", "2 дня назад", NotificationType.NEW_TENDER, true)
    )

    val monthlyVolume = listOf(
        MonthPoint("Сен", 12), MonthPoint("Окт", 18),
        MonthPoint("Ноя", 9),  MonthPoint("Дек", 21)
    )
    val categoryShare = listOf(
        CategorySlice("Строительство", 42), CategorySlice("IT и связь", 28),
        CategorySlice("Услуги", 18),        CategorySlice("Медицина", 12)
    )

    val user = UserProfile(
        fio = "Иванов Алексей Сергеевич",
        email = "alexey@company.ru",
        organization = "ООО «Строй Проект»",
        sphere = "Строительство"
    )
}

fun Long.formatMoney(): String {
    val s = this.toString()
    val grouped = s.reversed().chunked(3).joinToString(" ").reversed()
    return "$grouped ₽"
}
