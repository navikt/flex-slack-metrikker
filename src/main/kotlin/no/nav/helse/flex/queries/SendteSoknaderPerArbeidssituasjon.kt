package no.nav.helse.flex.queries

import com.google.cloud.bigquery.BigQuery
import com.google.cloud.bigquery.JobInfo
import com.google.cloud.bigquery.QueryJobConfiguration
import com.google.cloud.bigquery.TableResult
import no.nav.helse.flex.slack.MarkdownSection
import no.nav.helse.flex.slack.MarkdownText

fun BigQuery.finnSisteDagsSendteSoknaderPerArbeidssituasjon(): Map<String, Int> {
    val query =
        """
        SELECT count(*) as antall, arbeidssituasjon
        FROM `flex-prod-af40.sykepengesoknad_datastream.public_sykepengesoknad`
        WHERE status = 'SENDT'
        AND DATE(sendt) = DATE_SUB(CURRENT_DATE(), INTERVAL 1 DAY)
        AND arbeidssituasjon IS NOT NULL
        GROUP BY arbeidssituasjon
        """.trimIndent()

    val queryConfig = QueryJobConfiguration.newBuilder(query).build()
    val queryJob = this.create(JobInfo.newBuilder(queryConfig).build())
    val result: TableResult = queryJob.getQueryResults()

    val ret: HashMap<String, Int> = hashMapOf()
    for (row in result.iterateAll()) {
        ret[row.get("arbeidssituasjon").stringValue] = row.get("antall").longValue.toInt()
    }
    return ret.toMap()
}

fun Map<String, Int>.soknaderPerArbeidssituasjonTilBlock(): MarkdownSection {
    val builder = StringBuilder()

    builder.append("\n:briefcase: Fordelt på arbeidssituasjon\n\n")
    this.entries.sortedByDescending { it.value }.forEach { (key, value) ->
        builder.append("> *${key.lowercase()}*: $value\n")
    }

    return MarkdownSection(text = MarkdownText(text = builder.toString()))
}
