import org.mindrot.jbcrypt.BCrypt;

public class BCryptGen {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java BCryptGen <password1> [password2 ...]");
            return;
        }
        for (String pw : args) {
            String hash = BCrypt.hashpw(pw, BCrypt.gensalt(10));
            System.out.println(pw + " => " + hash);
        }
    }
}
