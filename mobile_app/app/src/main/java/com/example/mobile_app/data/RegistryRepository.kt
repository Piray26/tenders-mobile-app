package com.example.mobile_app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class RegistryRepository(private val dao: RegistryDao) {
    val tenders = dao.observeProcurements()
        .map { rows -> rows.map { it.toTender() } }
        .flowOn(Dispatchers.Default)

    fun observeFavorites(email: String) = dao.observeFavorites(email).map { it.toSet() }

    suspend fun toggleFavorite(email: String, id: Int) = dao.toggleFavorite(email, id)

    suspend fun refresh(token: String) {
        val snapshot = backendRequest("/procurements", token = token) { response ->
            val array = JSONArray(response)
            List(array.length()) { index ->
                val record = array.getJSONObject(index)
                val documents = record.getJSONArray("documents")
                documents.toDocuments()
                ProcurementEntity(
                    id = record.getInt("id"),
                    kind = record.readStringEnum<TenderKind>("kind").name,
                    title = record.getString("title"),
                    organization = record.getString("organization"),
                    amountRub = record.getLong("amount_rub"),
                    deadlineDate = record.getString("deadline_date"),
                    region = record.getString("region"),
                    city = record.getString("city"),
                    category = record.getString("category"),
                    status = record.readStringEnum<TenderStatus>("status").name,
                    description = record.getString("description"),
                    documentsJson = documents.toString()
                )
            }
        }
        dao.replaceProcurements(snapshot)
    }
}

private inline fun <reified T : Enum<T>> org.json.JSONObject.readStringEnum(key: String): T {
    val value = getString(key)
    return enumValues<T>().firstOrNull { it.name == value }
        ?: throw AuthException("Сервер вернул неизвестное значение поля $key")
}

private fun JSONArray.toDocuments(): List<TenderDocument> = List(length()) { index ->
    val document = getJSONObject(index)
    TenderDocument(document.getString("name"), document.getString("size"), document.getString("type"))
}

private fun ProcurementEntity.toTender(): Tender {
    val utc = TimeZone.getTimeZone("UTC")
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { timeZone = utc }
    val formatter = SimpleDateFormat("'до' d MMM", Locale.forLanguageTag("ru-RU")).apply { timeZone = utc }
    val deadline = runCatching { parser.parse(deadlineDate)?.let(formatter::format) }.getOrNull()
    return Tender(
        id = id,
        title = title,
        organization = organization,
        amountRub = amountRub,
        deadlineText = deadline ?: deadlineDate,
        city = city,
        category = category,
        status = TenderStatus.valueOf(status),
        partnerLogo = "",
        description = description,
        myStatus = WorkStatus.NONE,
        documents = JSONArray(documentsJson).toDocuments(),
        kind = TenderKind.valueOf(kind)
    )
}
