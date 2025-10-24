package com.example.curity.AuthZENTokenProcedure.authzen;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class AuthZenPdpResponseParser {
    private AuthZenPdpResponseParser() {}

    public static AuthZenPdpResponse parse(String json) {
        JSONObject root = new JSONObject(json);

        //single decision
        if (root.has("decision") && !root.has("evaluations") && !root.has("results")) {
            return new AuthZenDecisionResponseAuthZen(root.getBoolean("decision"));
        }

        //evaluations -> list of decisions
        if (root.has("evaluations")) {
            JSONArray arr = root.getJSONArray("evaluations");
            List<Boolean> decisions = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject eval = arr.getJSONObject(i);
                if (eval.has("decision")) {
                    decisions.add(eval.getBoolean("decision"));
                }
            }
            return new AuthZenEvaluationsResponseAuthZen(decisions);
        }

        //search results -> list of resources
        if (root.has("results")) {
            JSONArray arr = root.getJSONArray("results");
            List<AuthZenResource> resources = new ArrayList<>(arr.length());

            for (int i = 0; i < arr.length(); i++) {
                JSONObject result = arr.getJSONObject(i);
                if (result.has("id") && result.has("type")) {
                    String type = result.has("type") ? result.getString("type") : null;
                    String id   = result.has("id")   ? result.getString("id")   : null;
                    resources.add(new AuthZenResource(type, id));
                }
            }
            return new AuthZenSearchResponse(resources);
        }

        throw new IllegalArgumentException("Unrecognized PDP response");
    }
}
