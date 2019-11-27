package GoApp.ListingCore;

import java.nio.file.Paths;

import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;

import GoApp.Configuration;
import GoApp.Setup;
import JLog2.JLog;

public class BastionToRds {
	
	private static JSch jsch;
	private static Session session;
	
	private static final String sshUser = Configuration.getString("ssh.user");
	private static final String sshHost = Configuration.getString("ssh.host");
	private static final int sshPort = Configuration.getInt("ssh.port");
	
	private static void setJsch() throws JSchException {
		
		if (jsch != null)
			return;
		
		jsch = new JSch();
		
		jsch.addIdentity(Paths.get(Setup.getUserHome().toString(),
				".ssh", "ecellmagento.pem").toString());
	}
	
	private static void createSession() throws JSchException {
		
		if (isConnected())
			return;
		
		session = jsch.getSession(sshUser, sshHost, sshPort);
        session.setConfig("StrictHostKeyChecking", "no");
	}
	
	public static boolean isConnected() throws JSchException {
		
		setJsch();
		
		if (session == null)
			return false;
		return session.isConnected();
	}
	
	public static int getLocalPort() {
		return 4000;
	}
	
	public static void connect() throws JSchException {
		
		createSession();
		
		try {
			
	        JLog.fine("Establishing Connection...");
	        session.connect();

	        String rhost = "mm1ml3y7ru477jw.cfbhckzwnoci.us-west-2.rds.amazonaws.com";
	        int rport = 3306;
	        
	        JLog.fine("Setting Port Forwarding...");
	        session.setPortForwardingL(getLocalPort(), rhost, rport);
	        
	        JLog.fine("127.0.0.1:" + getLocalPort() + " -> " + rhost + ":" + rport);
	        
        }
		catch(Exception exc){ JLog.printStackTrace(exc); }
	}
	
	public static void disconnect() throws JSchException {
		
		if (isConnected())
			session.disconnect();
		
		session = null;
		jsch.removeAllIdentity();
	}
}
