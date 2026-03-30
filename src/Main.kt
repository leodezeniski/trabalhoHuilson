fun main() {
    println("Digite uma expressão (mínimo 9 caracteres):")
    val input = readLine() ?: ""

    if (input.length < 9) {
        println("Erro: mínimo de 9 caracteres.")
        return
    }

    try {
        val resultado = calcular(input)
        println("Resultado: $resultado")
    } catch (e: Exception) {
        println("Erro: ${e.message}")
    }
}

fun calcular(expr: String): Double {
    val output = mutableListOf<String>()
    val operadores = mutableListOf<Char>()

    val tokens = tokenize(expr)

    for (token in tokens) {
        when {
            token.toDoubleOrNull() != null -> output.add(token)

            token == "(" -> operadores.add('(')

            token == ")" -> {
                while (operadores.isNotEmpty() && operadores.last() != '(') {
                    output.add(operadores.removeLast().toString())
                }
                operadores.removeLast()
            }

            token.length == 1 && token[0] in "+-*/" -> {
                val op = token[0]
                while (operadores.isNotEmpty() &&
                    precedencia(operadores.last()) >= precedencia(op)) {
                    output.add(operadores.removeLast().toString())
                }
                operadores.add(op)
            }
        }
    }

    while (operadores.isNotEmpty()) {
        output.add(operadores.removeLast().toString())
    }

    return avaliarPosfixa(output)
}

fun tokenize(expr: String): List<String> {
    val tokens = mutableListOf<String>()
    var numero = ""

    val exprCorrigida = expr.replace(Regex("(\\d)\\("), "$1*(")

    for (c in exprCorrigida) {
        when {
            c.isDigit() || c == '.' -> numero += c

            c in "+-*/()" -> {
                if (numero.isNotEmpty()) {
                    tokens.add(numero)
                    numero = ""
                }
                tokens.add(c.toString())
            }

            c == ' ' -> {
                if (numero.isNotEmpty()) {
                    tokens.add(numero)
                    numero = ""
                }
            }
        }
    }

    if (numero.isNotEmpty()) tokens.add(numero)

    return tokens
}

fun precedencia(op: Char): Int {
    return when (op) {
        '+', '-' -> 1
        '*', '/' -> 2
        else -> 0
    }
}

fun avaliarPosfixa(tokens: List<String>): Double {
    val stack = mutableListOf<Double>()

    for (token in tokens) {
        if (token.toDoubleOrNull() != null) {
            stack.add(token.toDouble())
        } else {
            val b = stack.removeLast()
            val a = stack.removeLast()

            val res = when (token) {
                "+" -> a + b
                "-" -> a - b
                "*" -> a * b
                "/" -> a / b
                else -> throw Exception("Operador inválido")
            }

            stack.add(res)
        }
    }

    return stack.last()
}