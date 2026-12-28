package no.nav.helse.flex.queries

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SendteSoknaderPerArbeidssituasjonTest {
    @Test
    fun `skal sortere søknader per arbeidssituasjon synkende`() {
        mapOf(
            "FRILANSER" to 3,
            "ARBEIDSTAKER" to 10,
        ).soknaderPerArbeidssituasjonTilBlock().text.text.trim() shouldBe
            """
            :briefcase: Fordelt på arbeidssituasjon
            
            > *arbeidstaker*: 10
            > *frilanser*: 3
            """.trimIndent()
    }
}
