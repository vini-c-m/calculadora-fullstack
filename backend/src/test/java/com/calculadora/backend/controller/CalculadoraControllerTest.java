package com.calculadora.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CalculadoraControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private double extrairResultado(MvcResult resultado) throws Exception {
        String corpo = resultado.getResponse().getContentAsString();
        return new ObjectMapper().readTree(corpo).get("resultado").asDouble();
    }

    @Test
    void calcularPercentualIsolado() throws Exception {
        mockMvc.perform(post("/api/calculadora/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expressao\":\"50%\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(0.5));
    }

    @Test
    void calcularPercentualAposSoma() throws Exception {
        mockMvc.perform(post("/api/calculadora/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expressao\":\"200 + 10%\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(220.0));
    }

    @Test
    void calcularExpressaoInvalidaRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expressao\":\"%5\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void calcularExpressaoComSinalNegativoUnario() throws Exception {
        mockMvc.perform(post("/api/calculadora/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expressao\":\"5 + -3\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(2.0));
    }

    @Test
    void divisaoPorZeroNoEndpointDeExpressaoRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expressao\":\"10 / 0\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarSomaRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"ADD\",\"operandos\":[2,3]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(5.0));
    }

    @Test
    void executarSubtracaoRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"SUBTRACT\",\"operandos\":[10,4]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(6.0));
    }

    @Test
    void executarMultiplicacaoRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"MULTIPLY\",\"operandos\":[3,4]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(12.0));
    }

    @Test
    void executarDivisaoRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"DIVIDE\",\"operandos\":[10,2]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(5.0));
    }

    @Test
    void executarDivisaoPorZeroRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"DIVIDE\",\"operandos\":[10,0]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarCodigoNaoSuportadoRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"POW\",\"operandos\":[2,3]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarQuantidadeDeOperandosInvalidaRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"ADD\",\"operandos\":[2]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarPotenciaRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"POWER\",\"operandos\":[2,10]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(1024.0));
    }

    @Test
    void executarPotenciaComBaseZeroExpoenteNegativoRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"POWER\",\"operandos\":[0,-2]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarRaizQuadradaRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"SQRT\",\"operandos\":[9]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(3.0));
    }

    @Test
    void executarRaizQuadradaDeNegativoRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"SQRT\",\"operandos\":[-4]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarRaizCubicaDeNegativoRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"CBRT\",\"operandos\":[-8]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(-2.0));
    }

    @Test
    void executarValorAbsolutoRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"ABS\",\"operandos\":[-7]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(7.0));
    }

    @Test
    void executarPorcentagemRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"PERCENT\",\"operandos\":[50]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(0.5));
    }

    @Test
    void executarFatorialRetornaResultadoCorreto() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"FACTORIAL\",\"operandos\":[5]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resultado").value(120.0));
    }

    @Test
    void executarFatorialDeNegativoRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"FACTORIAL\",\"operandos\":[-5]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarFatorialDeDecimalRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"FACTORIAL\",\"operandos\":[4.5]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarFatorialAcimaDoLimiteRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"FACTORIAL\",\"operandos\":[171]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarSenoEmGrausRetornaResultadoCorreto() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"SIN\",\"operandos\":[30],\"modoAngular\":\"DEG\"}"))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals(0.5, extrairResultado(resultado), 1e-9);
    }

    @Test
    void executarCossenoEmGrausRetornaResultadoCorreto() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"COS\",\"operandos\":[60],\"modoAngular\":\"DEG\"}"))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals(0.5, extrairResultado(resultado), 1e-9);
    }

    @Test
    void executarTangenteEmGrausRetornaResultadoCorreto() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"TAN\",\"operandos\":[45],\"modoAngular\":\"DEG\"}"))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals(1.0, extrairResultado(resultado), 1e-9);
    }

    @Test
    void executarSenoEmRadianosRetornaResultadoCorreto() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"SIN\",\"operandos\":[0.5235987756],\"modoAngular\":\"RAD\"}"))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals(0.5, extrairResultado(resultado), 1e-9);
    }

    @Test
    void executarTangenteDeNoventaGrausRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"TAN\",\"operandos\":[90],\"modoAngular\":\"DEG\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarSenoComModoAngularInvalidoRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"SIN\",\"operandos\":[30],\"modoAngular\":\"GRAUS\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarSenoSemModoAngularRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"SIN\",\"operandos\":[30]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarSenoComQuantidadeDeOperandosInvalidaRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"SIN\",\"operandos\":[30,45],\"modoAngular\":\"DEG\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarLogRetornaResultadoCorreto() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"LOG\",\"operandos\":[100]}"))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals(2.0, extrairResultado(resultado), 1e-9);
    }

    @Test
    void executarLnRetornaResultadoCorreto() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"LN\",\"operandos\":[" + Math.E + "]}"))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals(1.0, extrairResultado(resultado), 1e-9);
    }

    @Test
    void executarLogDeZeroRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"LOG\",\"operandos\":[0]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarLogDeNegativoRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"LOG\",\"operandos\":[-10]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarLnDeZeroRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"LN\",\"operandos\":[0]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarLnDeNegativoRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"LN\",\"operandos\":[-5]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void executarLogComQuantidadeDeOperandosInvalidaRetorna400() throws Exception {
        mockMvc.perform(post("/api/calculadora/executar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"LOG\",\"operandos\":[1,2]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }
}
