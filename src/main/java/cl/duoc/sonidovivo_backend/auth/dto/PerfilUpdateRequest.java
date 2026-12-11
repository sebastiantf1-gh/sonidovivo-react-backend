package cl.duoc.sonidovivo_backend.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Solo datos personales. Si el cliente envía "rol", "email" u otro campo, se rechaza con 400:
// nadie puede cambiar su rol ni modificar datos ajenos desde el perfil.
@Data
@JsonIgnoreProperties(ignoreUnknown = false)
public class PerfilUpdateRequest {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 100, message = "El apellido no puede superar 100 caracteres")
    private String apellido;

    @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
    private String numeroTelefono;
}
