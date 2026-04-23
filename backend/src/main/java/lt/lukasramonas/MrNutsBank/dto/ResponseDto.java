package lt.lukasramonas.MrNutsBank.dto;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * <p>
 * The class {@code ResponseDto} SHOULD be used in every response to the client to establish a standard for the way the app's responses are shaped.
 * <p>
 * Basically all it does is add a timestamp & status code to each response.
 * <p>
 **/
public class ResponseDto {

    @JsonUnwrapped
    Map<String, Object> response;

    /**
     * Constructor for {@code ResponseDto}
     * @param   statusCode  Http status code of the response
     * @param   response    A Map object with the desired payload
     **/
    public ResponseDto(int statusCode, Map<String, Object> response) {
        this.response = new LinkedHashMap<>();
        this.response.put("timestamp", new Date(System.currentTimeMillis()));
        this.response.put("status", statusCode);
        this.response.putAll(response);
    }

    @JsonAnyGetter
    public Map<String, Object> getResponse() {
        return response;
    }

    @JsonAnySetter
    public void setResponse(Map<String, Object> response) {
        this.response = response;
    }
}