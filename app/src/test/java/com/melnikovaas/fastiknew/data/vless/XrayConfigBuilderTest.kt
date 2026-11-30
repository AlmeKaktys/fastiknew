package com.melnikovaas.fastiknew.data.vless

import com.melnikovaas.fastiknew.domain.model.VlessConfig
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Проверяем, что сборщик создаёт правильную JSON-конфигурацию
class XrayConfigBuilderTest {

    private val builder = XrayConfigBuilder()

    private val config = VlessConfig(
        name = "Тест",
        address = "203.0.113.10",
        port = 443,
        uuid = "11111111-2222-3333-4444-555555555555",
        flow = "xtls-rprx-vision",
        network = "tcp",
        security = "reality",
        sni = "example.com",
        fingerprint = "firefox",
        publicKey = "TEST_PUBLIC_KEY",
        shortId = "abcd1234",
        spiderX = "/test"
    )

    @Test
    fun `конфигурация содержит нужные блоки`() {
        val json = JSONObject(builder.build(config))

        assertTrue(json.has("log"))
        assertTrue(json.has("dns"))
        assertTrue(json.has("inbounds"))
        assertTrue(json.has("outbounds"))
        // Счётчики нужны для будущего экрана статистики
        assertTrue(json.has("stats"))
        assertTrue(json.has("policy"))
    }

    @Test
    fun `вход настроен как tun`() {
        val inbound = JSONObject(builder.build(config))
            .getJSONArray("inbounds")
            .getJSONObject(0)

        assertEquals("tun", inbound.getString("protocol"))
        assertEquals("xray0", inbound.getJSONObject("settings").getString("name"))
    }

    @Test
    fun `выход содержит адрес сервера и UUID`() {
        val outbound = JSONObject(builder.build(config))
            .getJSONArray("outbounds")
            .getJSONObject(0)

        assertEquals("vless", outbound.getString("protocol"))

        val user = outbound.getJSONObject("settings")
            .getJSONArray("vnext")
            .getJSONObject(0)
            .getJSONArray("users")
            .getJSONObject(0)

        assertEquals(config.uuid, user.getString("id"))
        assertEquals("none", user.getString("encryption"))
        assertEquals("xtls-rprx-vision", user.getString("flow"))
    }

    @Test
    fun `настройки reality передаются в streamSettings`() {
        val reality = JSONObject(builder.build(config))
            .getJSONArray("outbounds")
            .getJSONObject(0)
            .getJSONObject("streamSettings")
            .getJSONObject("realitySettings")

        assertEquals("example.com", reality.getString("serverName"))
        assertEquals("firefox", reality.getString("fingerprint"))
        assertEquals("TEST_PUBLIC_KEY", reality.getString("publicKey"))
    }

    @Test
    fun `без flow поле не добавляется`() {
        val noFlow = config.copy(flow = "")
        val user = JSONObject(builder.build(noFlow))
            .getJSONArray("outbounds")
            .getJSONObject(0)
            .getJSONObject("settings")
            .getJSONArray("vnext")
            .getJSONObject(0)
            .getJSONArray("users")
            .getJSONObject(0)

        assertFalse(user.has("flow"))
    }

    @Test
    fun `неподдерживаемый транспорт даёт ошибку`() {
        val badConfig = config.copy(network = "ws")

        try {
            builder.build(badConfig)
            assertTrue("Ожидали ошибку", false)
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("ws"))
        }
    }
}
