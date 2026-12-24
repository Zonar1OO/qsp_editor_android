package com.qsp.editor.qsp

/**
 * Набор ключевых слов и встроенных команд языка QSP.
 * QSP нечувствителен к регистру, поэтому при сравнении слова приводим к lower case.
 */
object QspKeywords {

    /** Структурные блоки языка. */
    val STRUCTURAL: Set<String> = setOf(
        "act", "loc", "end",
        "if", "else", "elseif",
        "while", "for",
        "break", "continue",
        "func", "endfunc",
        "dynamic", "enddynamic",
        "label", "exit", "stop", "return"
    )

    /** Встроенные команды/функции QSP. */
    val FUNCTIONS: Set<String> = setOf(
        "kill", "clr", "cls",
        "gs", "gt", "gm", "gn", "gnum",
        "msg", "p", "pl",
        "inv", "use", "unuse", "take", "drop",
        "wait", "xgoto", "exec", "goto", "view",
        "play", "stopplay",
        "set", "add", "del", "isnum", "str", "num", "rand",
        "iif", "size", "rgb",
        "arrinit", "arrclear", "arrcomp", "arrmins", "arrmaxs",
        "arrsum", "arrprod", "sort", "msecs",
        "pack", "unpack", "geturl", "send", "close", "free", "locname"
    )

    /** Константы/литералы. */
    val CONSTANTS: Set<String> = setOf("true", "false", "nil", "null")
}
