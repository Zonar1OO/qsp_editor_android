package com.qsp.editor.qsp

/**
 * Ключевые слова QSP по официальной грамматике (QSPFoundation/qsp, help/qsp_grammar.peg)
 * и таблице statement'ов (qsp/statements.c). Язык регистронезависим.
 */
object QspKeywords {

    /** Операторы-слова и statement'ы (плюс set/let/local/alias/act/if/else/elseif/end/loop/while/step). */
    val STATEMENTS: Set<String> = setOf(
        // блочная структура
        "act", "if", "else", "elseif", "end", "loop", "while", "step",
        "set", "let", "local", "alias",
        // поток управления
        "exit", "jump", "gosub", "gs", "goto", "gt", "xgoto", "xgt", "exec", "dynamic",
        // вывод
        "msg", "wait", "p", "pl", "nl", "clear", "clr",
        "*p", "*pl", "*nl", "*clear", "*clr",
        "cls", "cmdclear", "cmdclr",
        // действия и объекты
        "cla", "delact", "addobj", "delobj", "modobj", "resetobj", "killobj",
        "unselect", "unsel", "showacts", "showobjs", "showstat", "showinput",
        // переменные и массивы
        "setvar", "insvar", "killvar", "killall", "copyarr", "movearr",
        "sortarr", "scanstr", "unpackarr",
        // меню, таймер, медиа
        "menu", "settimer", "play", "close", "view", "refint",
        // файлы и библиотеки
        "opengame", "savegame", "openqst", "inclib", "freelib",
        // логические операторы-слова (в выражениях)
        "and", "or", "mod",
        // унарные операторы-слова
        "no", "obj", "loc",
    )

    /** Встроенные функции (functionName из грамматики). */
    val FUNCTIONS: Set<String> = setOf(
        "desc", "max", "min", "rand", "rnd", "val", "iif", "dyneval", "func",
        "input", "usrtxt", "user_text", "maintxt", "stattxt",
        "getobj", "countobj", "selobj", "curloc", "curobjs", "selact", "curacts",
        "arrsize", "arrtype", "arrkey", "arritem", "arrpack", "arrpos", "arrcomp",
        "strcomp", "strfind", "strpos", "instr", "isnum", "trim",
        "ucase", "lcase", "len", "mid", "replace", "str",
        "isplay", "rgb", "msecscount", "qspver",
    )

    /** Звёздные ключевые слова — разбираются отдельно, начинаются с '*'. */
    val STAR_STATEMENTS: List<String> = listOf("*clear", "*clr", "*nl", "*pl", "*p")

    /** Все слова для автодополнения. */
    val ALL: List<String> = (STATEMENTS + FUNCTIONS).sorted()

    /** Подсказки по префиксу (регистронезависимо). */
    fun suggestions(prefix: String, limit: Int = 8): List<String> {
        if (prefix.isEmpty()) return emptyList()
        val p = prefix.lowercase()
        return ALL.asSequence()
            .filter { it.startsWith(p) && !it.equals(prefix, ignoreCase = true) }
            .take(limit)
            .toList()
    }
}
