/*
1. the enum permission :
@RequiredArgsConstructor
 we have to add this if we are going to put attribut ....
2. instead f doing a permission to read and a permission to write we can
do one for every crude method ---->
this way we can be more specific.

3.and @getter for the private final attribute
------------------------------------------------------------------------------------
role class enum:

we add a method

    public List<SimpleGrantedAuthority> getAuthorities() {
        var authorities = getPermissions()
                .stream()
                .map(permission -> new SimpleGrantedAuthority(permission.getPermission()))
                .collect(Collectors.toList());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));
        return authorities;


        **because user class doesn't understand permission it only understand grantedAuthority.
        we take the permissions of every role we go through them and turn it into grantedAuthorites.


 // Basic patient role - can only view own records
    PATIENT(Collections.emptySet()),
    **** and here even though patient can see his /her owr records we don't giveher/him the permission
    to have access to everything.


     @Getter
    private final Set<Permission> permissions;
 and obviously inside the role we have set of permissions and so we have to add arg constructor

---------------------------------------------------------------------------------------------------------------
user class: ////// now ofcourse userRepository

in this class we implement UserDetail and override the methods in there
and we put insie the user :
id/name/email/password/role/roleid/tokens ans mapped by user so inside the token
u will find user object.



 part b :the repo is to help u to fetch users either by :1, email or 2. by roleID AND role so it takes role +role id and gets u ?
 1️⃣ findByEmail(String email)

When you need it:

A user is trying to log in.

You get their email and password from the request.

You need to fetch the user by email to:

Check if the email exists

Verify the password

Load the user’s role and permissions

Why you need it: Without this, you can’t authenticate a user.

2️⃣ findByRoleEntityIdAndRole(Long roleEntityId, Role role)

When you need it:

You know the role entity ID (like doctorId or patientId) and the role type (DOCTOR, PATIENT).

You want to find the exact user account linked to that role entity.

Why you need it:

Suppose a doctor logs in using their doctor ID in the system.

You want to fetch the User object associated with that doctor.

This method allows you to map role entities to users.

--------------------------------------------------------------------------------------------
token class :  /////repo
In the database, the Token table only stores the user_id as a foreign key,
 so it does not carry the full User object,
 keeping it light and efficient. In Java code using JPA,
  each Token has a User user field,
  allowing easy access to all user attributes through token.getUser(),
   and each User has a List<Token> tokens to view all tokens belonging to that user.
   The mappedBy = "user" in User.tokens tells JPA that this list does not own the foreign key,
   it is just a mapped view. With FetchType
   .LAZY, the User object is only loaded when needed,
    avoiding unnecessary heavy objects.
     This bidirectional mapping allows convenient navigation both ways,
      while the database stores only IDs,
      ensuring flexibility and efficiency without duplicating data.




      part b:
      TokenRepository: find tokens either by string or by valid tokens for a user.
The findAllValidTokenByUser query is important for revoking old tokens or checking active sessions.
findAllValidTokenByUser(Long id)

When you need it:

You want to check all active tokens a user has.

Example scenarios:

User logs out: revoke all tokens → mark them expired or revoked

Check active sessions: only allow some devices

Security audit: see which tokens are still valid

Why you need it:

You can clean up old tokens, enforce logout rules, and validate tokens efficiently.

4️⃣ findByToken(String token)

When you need it:

A client sends a Bearer token in a request.

You need to check:

Does this token exist in the database?

Is it revoked or expired?

Who is the user owning this token?

Why you need it:

This is essential for validating requests in your API.

Without it, you can’t tell if a token is real and valid.

      -------------------------------------------------------------------------------------------------
      token-type class:
      BEARER → you don’t send username/password every request, the token itself is enough.

Other types → may require additional info or different rules.
-------------------------------------------------------------------------------------------------------
JWT service class:
first we add:
# JWT secret key (Base64 encoded)
application.security.jwt.secret-key=45P9bgDqK+Y5/8mLgRI3B5YvxzW7tKYvyl5aSIb4Qlb78eC21uC7n7t+AdLEaGN+

# Access token expiration time in milliseconds (e.g., 24 hours)
application.security.jwt.expiration=86400000

# Refresh token expiration time in milliseconds (e.g., 7 days)
application.security.jwt.refresh-token.expiration=604800000

 in properties....


getSignInKey() → builds the signing key from your secret.

📖 2. Claims Extraction (reading data from a token)

extractAllClaims(String token) → parse JWT into claims.

extractClaim(String token, Function<Claims, T> resolver) → general helper to get any claim.

extractUsername(String token) → uses extractClaim() to get subject.

extractExpiration(String token) → uses extractClaim() to get expiration.

isTokenExpired(String token) → checks if expired.

🏗 3. Token Building (creating new tokens)

buildToken(Map<String,Object> extraClaims, UserDetails user, long expiration) → core builder.

generateToken(UserDetails user) → normal access token.

generateRefreshToken(UserDetails user) → longer-lived refresh token.

✅ 4. Validation

isTokenValid(String token, UserDetails user) → ensures correct user + not expired.

⚡ So yes: 10 methods.
You can memorize them like this roadmap:

Key → Claims → Expiration → Build → Generate → Validate




***********************
@Service
public class JwtService {

    // 1️⃣ Secret key from application.properties
    @Value("${application.security.jwt.secret-key}")
    private String secretKey;
    // Purpose: used to sign and validate JWTs. Must be Base64-encoded and secure.

    // 2️⃣ Access token expiration in ms
    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;
    // Purpose: how long a normal access token is valid.

    // 3️⃣ Refresh token expiration in ms
    @Value("${application.security.jwt.refresh-token.expiration}")
    private long refreshExpiration;
    // Purpose: how long a refresh token is valid. Typically longer than access token.

    // ----------------------
    // 4️⃣ Convert secretKey to signing key
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    // Purpose: Turns the Base64 secret string into a Key object used for signing/verifying.

    // ----------------------
    // 5️⃣ Core method to build a token
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        return Jwts
                .builder()
                .setClaims(extraClaims) // add extra info if any
                .setSubject(userDetails.getUsername()) // who this token is for
                .setIssuedAt(new Date(System.currentTimeMillis())) // current time
                .setExpiration(new Date(System.currentTimeMillis() + expiration)) // expiry
                .signWith(getSignInKey(), SignatureAlgorithm.HS256) // sign it
                .compact();
    }
    // Purpose: Core factory method to actually create the JWT string.
    // Notes: This is where the token is signed and timestamped.

    // ----------------------
    // 6️⃣ Generate standard access token (no extra claims)
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }
    // Purpose: Create a standard access token for a
     user without extra info.


    // ----------------------
    // 7️⃣ Generate access token with extra claims
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }
    // Purpose: Create an access token and include extra data if needed (roles, permissions, etc.).

    // ----------------------
    // 8️⃣ Generate refresh token
    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, refreshExpiration);
    }
    // Purpose: Create a long-lived refresh token to
     get a new access token later.


    // ----------------------
    // 9️⃣ Extract all claims from token
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    // Purpose: Parses the JWT string and returns the payload (claims).
    // Notes: Throws exception if token is invalid or tampered.

    // ----------------------
    // 🔟 Extract specific claim from token
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    // Purpose: Generic helper to pull any piece
     of info from a token (e.g., expiration, username).


    // ----------------------
    // 1️⃣1️⃣ Extract username from token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    // Purpose: Get the “subject” of the token, usually the user’s email or username.
    // Used to identify who the token belongs to.

    // ----------------------
    // 1️⃣2️⃣ Extract expiration date
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    // Purpose: Gets the expiration date from the token’s claims.

    // ----------------------
    // 1️⃣3️⃣ Check if token is expired
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    // Purpose: Helper to check expiration time.
     Used internally by isTokenValid.


    // ----------------------
    // 1️⃣4️⃣ Validate token
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }
    // Purpose: Ensure the token belongs to the correct user and hasn’t expired.
    // Notes: Always call this before trusting any token in your API.
}

 */