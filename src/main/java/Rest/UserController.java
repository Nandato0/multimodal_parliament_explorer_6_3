package Rest;


import Teilnehmer.Redner;
import com.nimbusds.oauth2.sdk.ErrorResponse;
import io.javalin.http.Context;
import io.javalin.openapi.*;
import io.javalin.http.NotFoundResponse;

/**
 * UserController
 */
public class UserController {

    @OpenApi(
            summary = "Get Alle Redner",
            operationId = "getAllUsers",
            path = "src/main/java/Teilnehmer/Redner.java",
            methods = HttpMethod.GET,
            tags = {"Redner"},
            responses = {
                    @OpenApiResponse(status = "200", content = {@OpenApiContent(from = Redner[].class)})
            }
    )

    /**
     * Git alle Redner
     */
    public static void getAll(Context ctx) {
        ctx.json(UserService.getAll());
    }

    @OpenApi(
            summary = "Get Redner anhand ID",
            operationId = "getUserById",
            path = "src/main/java/Teilnehmer/Redner.java",
            methods = HttpMethod.GET,
            pathParams = {@OpenApiParam(name = "RednerID", type = Integer.class, description = "Redner ID")},
            tags = {"Redner"},
            responses = {
                    @OpenApiResponse(status = "200", content = {@OpenApiContent(from = Redner.class)})
            }
    )

    /**
     * Gibt einen Redner zurück anhand der RednerID
     */
    public static void getOne(Context ctx) {
        Redner redner = UserService.findById(validPathParamUserId(ctx));
        if (redner == null) {
            throw new NotFoundResponse("User not found");
        } else {
            ctx.json(redner);
        }
    }

    /**
     * Abfang von fehler
     * @param ctx
     * @return
     */
    private static int validPathParamUserId(Context ctx) {
        return ctx.pathParamAsClass("userId", Integer.class).check(id -> id > 0, "ID muss größer als 0 sein").get();
    }

}