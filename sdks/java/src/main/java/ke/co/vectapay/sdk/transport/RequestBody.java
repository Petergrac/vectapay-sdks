package ke.co.vectapay.sdk.transport;

import java.util.List;

/** The body of an outgoing request: either a JSON payload or a multipart/form-data upload. */
public sealed interface RequestBody permits RequestBody.Json, RequestBody.Multipart {

    static RequestBody json(Object payload) {
        return new Json(payload);
    }

    static RequestBody multipart(List<Part> parts) {
        return new Multipart(parts);
    }

    /** A JSON body — {@code payload} is anything {@code JsonWriter.write} accepts. */
    record Json(Object payload) implements RequestBody {
    }

    /** A {@code multipart/form-data} body built by hand — no dependency pulls in a multipart library. */
    record Multipart(List<Part> parts) implements RequestBody {
    }

    sealed interface Part permits FieldPart, FilePart {
        String name();
    }

    record FieldPart(String name, String value) implements Part {
    }

    record FilePart(String name, String filename, byte[] content, String contentType) implements Part {
    }
}
