//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    println("Digite a expressão (Mínimo de 9 caracteres)")

    val entrada = readLine() ?: return //Lê cada linha do console!

    if (entrada.length < 9 ) {
        println("Expressão muito curta! Digite novamente!")
        return
    }

    val tokensBrutos = tokenize(entrada)

    if (tokensBrutos.isEmpty()) {
        println("Erro ao tokenizar a expressão.")
        return
    }

    val tokens = insertImplicitMultiplication(tokensBrutos)

    println("Tokens finais: $tokens")

    val parser = Parser(tokens)
    val resultado = parser.parseExpression()

    if (parser.hasMoreTokens()) {
        println("Aviso: Sobrou coisa na expressão depois de calcular. Verifique se digitou certo.")
    }

    println("Resultado: $resultado")
}

fun tokenize(expr: String): List<String> {
    val tokens = mutableListOf<String>()
    var i = 0

    while (i < expr.length) {
        val c = expr[i]

        when {
            c.isWhitespace() -> {
                // Ignora espaços
                i++
            }

            c.isDigit() || c == '.' -> {
                // Começa um número (pode ter mais de um dígito, ex: 123.45)
                val sb = StringBuilder()
                while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                    sb.append(expr[i])
                    i++
                }
                tokens.add(sb.toString())
            }

            c == '+' || c == '-' || c == '*' || c == '/' || c == '(' || c == ')' -> {
                tokens.add(c.toString())
                i++
            }

            else -> {
                println("Caractere inválido encontrado: '$c'")
                return emptyList()
            }
        }
    }

    return tokens
}

private fun String.isNumberToken(): Boolean =
    this.toDoubleOrNull() != null

fun insertImplicitMultiplication(tokens: List<String>): List<String> {
    if (tokens.isEmpty()) return tokens

    val result = mutableListOf<String>()

    for (i in tokens.indices) {
        val current = tokens[i]
        result.add(current)

        if (i < tokens.lastIndex) {
            val next = tokens[i + 1]

            val currIsNumberOrClose = current.isNumberToken() || current == ")"
            val nextIsNumberOrOpen = next.isNumberToken() || next == "("

            if (currIsNumberOrClose && nextIsNumberOrOpen) {
                result.add("*")
            }
        }
    }

    return result
}

class Parser(private val tokens: List<String>) {
    private var pos = 0

    fun parseExpression(): Double {
        var value = parseTerm()

        while (pos < tokens.size) {
            val op = tokens[pos]
            if (op != "+" && op != "-") break

            pos++

            val right = parseTerm()
            value = if (op == "+") {
                value + right
            } else {
                value - right
            }
        }

        return value
    }

    private fun parseTerm(): Double {
        var value = parseFactor()

        while (pos < tokens.size) {
            val op = tokens[pos]
            if (op != "*" && op != "/") break

            pos++

            val right = parseFactor()
            value = if (op == "*") {
                value * right
            } else {
                value / right
            }
        }

        return value
    }

    private fun parseFactor(): Double {
        if (pos >= tokens.size) {
            error("Faltando número ou parêntese na expressão.")
        }

        val token = tokens[pos]

        return when {
            token == "(" -> {
                pos++ // pula o "("
                val value = parseExpression()
                if (pos >= tokens.size || tokens[pos] != ")") {
                    error("Faltando fechar parêntese.")
                }
                pos++ // pula o ")"
                value
            }

            token == "-" -> {
                // sinal negativo unário, ex: -5 ou -(2+3)
                pos++
                -parseFactor()
            }

            else -> {
                pos++
                token.toDoubleOrNull() ?: error("Número inválido: $token")
            }
        }
    }

    fun hasMoreTokens(): Boolean = pos < tokens.size
}