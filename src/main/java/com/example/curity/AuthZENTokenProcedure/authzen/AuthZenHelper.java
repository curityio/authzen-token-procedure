package com.example.curity.AuthZENTokenProcedure.authzen;

import com.example.curity.AuthZENTokenProcedure.config.AuthZENTokenProcedureConfig;
import com.example.curity.AuthZENTokenProcedure.procedures.AuthZENTokenProcedureConstants.ProcedureType;
import org.json.JSONArray;
import org.json.JSONObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthZenHelper
{
    private static final String SUBJECT = "subject";
    private static final String ACTION = "action";
    private static final String RESOURCE = "resource";
    private static final String CONTEXT = "context"; // unused right now
    private static String _type;
    private static final Logger _logger = LoggerFactory.getLogger(AuthZenHelper.class);

    public static String getAuthZenRequest(AuthZENTokenProcedureConfig config,
                                           String subject,
                                           String role,
                                           String action,
                                           String resource,
                                           String scope,
                                           String clientId)
    {

        if (resource.equals(ProcedureType.AUTHORIZATION_CODE))
        {
            _type = "user";
        }
        else if (resource.equals(ProcedureType.CLIENT_CREDENTIALS))
        {
            _type = "client";
        }

        final JSONObject subjectAttributes = new JSONObject()
                .put("type", _type)
                .put("id", subject);

        if (subjectAttributes.has("properties"))
        {
            subjectAttributes.getJSONObject("properties").put("role", role);
        }
        else
        {
            subjectAttributes.put("properties", new JSONObject().put("role", role));
        }

        if (config.getAuthzConfig().getClaimSearch())
        {
            _logger.debug("Performing AuthZen Claim Search");
            final JSONObject actionObj = new JSONObject().put("name", "delete");
            final JSONObject resourceObj = new JSONObject().put("type", "record");

            return new JSONObject()
                    .put(SUBJECT, subjectAttributes)
                    .put(ACTION, actionObj)
                    .put(RESOURCE, resourceObj)
                    .toString();
        }

        if (config.getAuthzConfig().getTokenEnrichment())
        {
            // Build two evaluations for "bronze" and "silver"
            _logger.debug("Performing AuthZen Multi Request");
            final JSONArray evaluations = new JSONArray();
            for (String level : new String[] { "bronze", "silver" })
            {
                final JSONObject levelResource = new JSONObject()
                        .put("type", "level")
                        .put("id", level)
                        .put("properties", new JSONObject()
                                .put("subscription", "subscription-1"));

                final JSONObject eval = new JSONObject()
                        .put(RESOURCE, levelResource)
                        .put(ACTION, new JSONObject().put("name", "issue"));

                evaluations.put(eval);
            }

            return new JSONObject()
                    .put(SUBJECT, subjectAttributes)
                    .put("evaluations", evaluations)
                    .toString();
        }

        final JSONObject resourceAttributes = new JSONObject()
                .put("type", "subscription")
                .put("id", "subscription-1");

        // Optionally add scope
        if (config.getAuthzConfig().getAuthorizeScope())
        {
            resourceAttributes.put("properties", new JSONObject().put("scope", scope));
        }

        // Optionally add clientId
        if (config.getAuthzConfig().getAuthorizeClient())
        {
            if (resourceAttributes.has("properties"))
            {
                resourceAttributes.getJSONObject("properties").put("clientId", clientId);
            }
            else
            {
                resourceAttributes.put("properties", new JSONObject().put("clientId", clientId));
            }
        }

        final JSONObject actionAttributes = new JSONObject()
                .put("name", "issue")
                .put("properties", new JSONObject()
                        .put("method", action));

        return new JSONObject()
                .put(SUBJECT, subjectAttributes)
                .put(RESOURCE, resourceAttributes)
                .put(ACTION, actionAttributes)
                .toString();
    }
}
