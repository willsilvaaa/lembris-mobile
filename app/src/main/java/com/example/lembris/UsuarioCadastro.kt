data class UsuarioCadastro(
    // Nomes das variáveis devem corresponder EXATAMENTE aos campos que o Django espera
    val nome: String,
    val email: String,
    val password: String
)