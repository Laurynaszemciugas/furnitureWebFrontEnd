package com.example.demo.Common.Logic;

import com.example.demo.Common.Common;
import com.example.demo.DTOS.Error.ErrorResponse;
import com.example.demo.DTOS.Error.FrontEndError;
import com.example.demo.Enums.Warnings;
import com.example.demo.ErrorHandling.Exseptions.HttpCallException;
import lombok.SneakyThrows;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

@Service
public class HttpCallLogic {

    Common common;
    SessionCrafter sessionCrafter;

    public HttpCallLogic(Common common) {
        this.common = common;
        this.sessionCrafter = new SessionCrafter();
    }

    private String baseURL =
            "https://furniturewebbackend-0v27.onrender.com/api/";


    ObjectMapper mapper = new ObjectMapper();
    HttpClient client = HttpClient.newHttpClient();

    @SneakyThrows
    public <R,T> R HttpCall(
            String endpoint,
            HttpMethod httpMethod,
            T data,
            Class<R> responseType,
            boolean pathVariable
    ) {
        String jwt = sessionCrafter.extractSession("JWT", String.class);



        return HttpCallWithJwt(
                endpoint,
                httpMethod,
                data,
                responseType,
                pathVariable,
                jwt
        );
    }


    public <R,T> R HttpCallWithJwt(String endpoint, HttpMethod httpMethod, T data, Class<R> responseType, boolean pathVariable, String jwt ){


        // un // this if want to work normally it is just quite difficult with it on to trobulshute pages
//        if (jwt == null || jwt.isBlank()) {
//            throw new HttpCallException(new FrontEndError(
//                    "You are not lossssgged in.",
//                    "Please log in again.",
//                    401
//            ));
//        }

        try {

            HttpRequest.BodyPublisher bodyPublisher;

            String pathValue = "";

            if (pathVariable) {
                pathValue = "/" + data;
            }

            //get full path
            String fullUrl = baseURL + endpoint + pathValue;


            if (data == null || httpMethod == HttpMethod.GET || httpMethod == HttpMethod.DELETE) {
                bodyPublisher = HttpRequest.BodyPublishers.noBody();
            } else {
                String jsonBody = mapper.writeValueAsString(data);
                bodyPublisher = HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8);
            }


            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseURL + endpoint + pathValue))
                    .header("Authorization", "Bearer " + jwt)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .timeout(java.time.Duration.ofSeconds(30))
                    .method(httpMethod.name(), bodyPublisher)
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            //get data response
            String body = response.body();
            int status = response.statusCode();

            // small data show
            System.out.println("=============================" + "=============================");
            System.out.println("HTTP CALL: " + httpMethod + " " + fullUrl);
            System.out.println("STATUS: " + status);
            System.out.println("BODY LENGTH: " + (body == null ? "null" : body.length()));
            String bod = body.length() > 10000 ? " Body to long " : body;
            System.out.println("BODY: >>>" + bod + "<<<");


            // unuthorized so basically JWT token


            if (status == 400) {
                ErrorResponse errorResponse =
                        mapper.readValue(body, ErrorResponse.class);

                return (R) errorResponse;
            }

            if (status == 401) {
                throw new HttpCallException(new FrontEndError(
                        "You are not logged in.",
                        "Please log in again.",
                        status));

            }

            System.out.println("parsing");
            mapper.readValue(body, responseType);
            System.out.println("parsed");

            // server is offline
            if (status == 502) {
                throw new HttpCallException(new FrontEndError(
                        "Server isn't responding",
                        "Please try again later.",
                        status));
            }

            return mapper.readValue(body, responseType);

         } catch (JacksonException e) {

        System.out.println("======================================");
        System.out.println("JACKSON DESERIALIZATION ERROR");
        System.out.println("Message: " + e.getMessage());
        System.out.println("Path: " + e.getPathReference());
        System.out.println("======================================");

        e.printStackTrace();

        throw new RuntimeException(e);

    } catch (Exception e) {

        System.out.println("======================================");
        System.out.println("HTTP CALL ERROR");
        System.out.println("Exception: " + e.getClass().getName());
        System.out.println("Message: " + e.getMessage());
        System.out.println("======================================");

        e.printStackTrace();

        throw new RuntimeException(e);
    }

    }




    public <T> void checkResponse(ErrorResponse response, String navigateInCaseOfSuccess, Consumer<Boolean> consumer, Boolean consumerValueInCaseOfSuccess){


        common.customActionsForNotification(response.getMessage(),response.getWarning(),navigateInCaseOfSuccess,true);

        // only if UI needs to get some information without going to another page
        if (
                response.getWarning() != Warnings.ERROR &&
                        navigateInCaseOfSuccess == null &&
                        consumer != null
        ){
            consumer.accept(consumerValueInCaseOfSuccess);
        }

        if(response.getWarning() == Warnings.ERROR &&
                navigateInCaseOfSuccess == null &&
                consumer != null){

        }
        consumer.accept(false);

    }

    public <R> R checkResponseNoGetValue(ErrorResponse response, String navigateInCaseOfSuccess){

        common.customActionsForNotification(response.getMessage(),response.getWarning(),navigateInCaseOfSuccess,false);

        if(response.getWarning() == Warnings.OK){
            return (R) response.getMessage();

        }

        return null;

    }




}
