import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/cadastro/") // O caminho 'api/cadastro/' vem após a URL base
    suspend fun cadastrarUsuario(@Body usuario: UsuarioCadastro): retrofit2.Response<Void>
}