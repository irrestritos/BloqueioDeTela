package com.irrestritos.bloqueio

import android.content.Context

enum class Gesto(val nome: String, val extra: String? = null) {
    BAIXO("Virar a tela para baixo"),
    BAIXO2("Virar duas vezes"),
    HORIZONTAL("Colocar na horizontal"),
    MESA("Deixar sobre a mesa ou pegar"),
    LATERAL("Agitar lateralmente"),
    LATERAL2("Agitar duas vezes"),
    VERTICAL("Sacudir para cima e para baixo"),
    PUNHO("Girar o punho"),
    VOLANTE("Girar como um volante e voltar"),
    FRENTE2("Dois movimentos rápidos para frente"),
    INCLINAR_LR("Inclinar para a esquerda ou direita e voltar"),
    INCLINAR_FB("Inclinar para frente ou para trás e voltar"),
    CIRCULO("Desenhar um círculo no ar"),
    COSTAS("Dois ou três toques nas costas"),
    LATERAL_TOQUE("Toque na lateral"),
    COBRIR2("Cobrir o sensor duas vezes"),
    OUVIDO("Levar ao ouvido"),
    BOLSO("Colocar no bolso ou tirar")
}

enum class Funcao(val nome: String, val pedeExtra: String? = null) {
    VOL_MAIS("Aumentar volume (mídia)"), VOL_MENOS("Baixar volume (mídia)"), BARRA("Abrir a barra de volume"),
    VOL_TOQUE("Ajustar volume do toque"), VOL_ALARME("Ajustar volume do alarme"),
    SILENCIAR("Silenciar"), VIBRAR("Modo vibrar"), NAO_PERTURBE("Ativar/desativar Não perturbe"),
    TOCAR("Tocar ou pausar"), PROXIMA("Próxima música"), ANTERIOR("Música anterior"),
    LIGAR_TELA("Ligar a tela"), BLOQUEAR("Bloquear a tela"),
    BRILHO_MAIS("Aumentar brilho"), BRILHO_MENOS("Diminuir brilho"), BRILHO_AUTO("Ligar/desligar brilho automático"),
    ROTACAO("Ligar/desligar rotação automática"), MANTER_ACESA("Manter a tela acesa"),
    CAPTURA("Captura de tela"), FILTRO_ESCURO("Filtro escuro sobre a tela"),
    LANTERNA("Ligar ou desligar a lanterna"),
    ABRIR_APP("Abrir um app", "Pacote do app (ex: com.whatsapp)"),
    ABRIR_SITE("Abrir um site", "Endereço do site"),
    LIGAR_CONTATO("Ligar para um contato", "Número do telefone"),
    ASSISTENTE("Abrir o assistente de voz"), ALARME("Criar alarme (minutos à frente)", "Minutos até o alarme"),
    TIMER("Criar timer (segundos)", "Duração em segundos"),
    VOLTAR("Voltar"), INICIO("Início"), RECENTES("Apps recentes"),
    NOTIFICACOES("Abrir notificações"), AJUSTES("Ajustes rápidos"), DESLIGAR("Menu de desligar"),
    ATENDER("Atender chamada"), ENCERRAR("Recusar/encerrar chamada"), SILENCIAR_TOQUE("Silenciar o toque da chamada"),
    HORA("Falar a hora"), BATERIA("Falar a bateria"),
    GRAVAR("Iniciar/parar gravação de áudio"), SALVAR_LOCAL("Salvar localização atual"),
    ENVIAR_LOCAL_SMS("Enviar localização por SMS", "Número do telefone"), SOCORRO("Disparar som de socorro"),
    WIFI_PAINEL("Abrir painel de Wi-Fi"), BLUETOOTH_PAINEL("Abrir painel de Bluetooth")
}

fun Context.regras() = getSharedPreferences("regras", Context.MODE_PRIVATE)
fun Context.extras() = getSharedPreferences("extras", Context.MODE_PRIVATE)
