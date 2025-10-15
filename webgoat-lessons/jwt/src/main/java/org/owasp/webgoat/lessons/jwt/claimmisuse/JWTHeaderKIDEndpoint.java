package org.owasp.webgoat.lessons.jwt.claimmisuse;

import org.springframework.web.bind.annotation.*;
import org.owasp.webgoat.assignments.AssignmentEndpoint;
import org.owasp.webgoat.assignments.AssignmentHints;
import org.owasp.webgoat.assignments.AttackResult;
import org.owasp.webgoat.assignments.AssignmentPath;
import org.owasp.webgoat.session.DatabaseUtilities;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.Map;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.JwtParser;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * JWT Header KID Endpoint - demonstrates JWT key ID manipulation vulnerability
 * This endpoint is intentionally vulnerable to SQL injection attacks
 * through the JWT header's 'kid' (Key ID) parameter.
 */
@AssignmentPath("/JWT/kid")
@AssignmentHints({"jwt-header-kid.hint1", "jwt-header-kid.hint2", "jwt-header-kid.hint3"})
public class JWTHeaderKIDEndpoint extends AssignmentEndpoint {

    @RequestMapping(method = RequestMethod.POST)
    @ResponseBody
    public AttackResult attack(@RequestParam String token) {
        try {
            // Extract the header to get the 'kid' parameter  
            String[] tokenParts = token.split("\\.");
            if (tokenParts.length < 2) {
                return failed(this).feedback("jwt.invalid.token").build();
            }

            // Decode the header to extract kid
            ObjectMapper mapper = new ObjectMapper();
            String headerJson = new String(java.util.Base64.getUrlDecoder().decode(tokenParts[0]));
            Map<String, Object> header = mapper.readValue(headerJson, Map.class);
            
            String kid = (String) header.get("kid");
            if (kid == null) {
                return failed(this).feedback("jwt.missing.kid").build();
            }

            // VULNERABILITY: This method contains an SQL injection vulnerability
            byte[] key = resolveSigningKeyBytes(kid);
            
            if (key == null) {
                return failed(this).feedback("jwt.invalid.kid").build();
            }

            // Verify the token with the resolved key
            JwtParser parser = Jwts.parser().setSigningKey(key);
            Jws<Claims> jwsClaims = parser.parseClaimsJws(token);
            
            Claims claims = jwsClaims.getBody();
            String username = claims.getSubject();
            
            if ("admin".equals(username)) {
                return success(this).feedback("jwt.kid.success").build();
            } else {
                return failed(this).feedback("jwt.wrong.user").build();
            }
            
        } catch (Exception e) {
            return failed(this).feedback("jwt.parsing.error").output(e.getMessage()).build();
        }
    }

    /**
     * SECURE METHOD: This method is now protected against SQL injection
     * Uses parameterized queries with PreparedStatement to safely handle user input
     * 
     * SECURITY FIX APPLIED:
     * - Replaced direct string concatenation with parameterized query
     * - Used PreparedStatement instead of Statement to prevent SQL injection
     * - Input validation and sanitization through parameter binding
     */
    private byte[] resolveSigningKeyBytes(String kid) {
        try {
            Connection connection = DatabaseUtilities.getConnection(getWebSession());
            
            // SECURITY FIX: Using parameterized query instead of string concatenation
            String query = "SELECT key_bytes FROM jwt_keys WHERE key_id = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            
            // Safely bind the kid parameter to prevent SQL injection
            preparedStatement.setString(1, kid);
            
            ResultSet resultSet = preparedStatement.executeQuery();
            
            if (resultSet.next()) {
                return resultSet.getBytes("key_bytes");
            }
            
            return null;
        } catch (SQLException e) {
            // Log the error but don't expose database details to the client
            System.err.println("Database error in resolveSigningKeyBytes: " + e.getMessage());
            return null;
        }
    }
}
