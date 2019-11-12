package GoApp;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class Configuration {

	private static final String CONFIGURATION_FILENAME = "config.json";
	
	public static JsonElement configuration;
	
	public static Path getFilePath() throws Exception {
		return Paths.get(Setup.getPath().toString(), CONFIGURATION_FILENAME);
	}

	public static boolean isReady() throws Exception {
		
		Path filePath = getFilePath();

		if (!filePath.toFile().exists())
			return false;
		
		if (configuration == null)
			return false;
		
		return true;
	}
	
	public static void update(String key, Object val) throws Exception {
		
		throw new Exception();
	}
	
	public static JsonElement get(String key) {
		
		String[] keys = key.split("\\.");
		JsonElement obj = configuration;
		
		for (String k : keys)
			obj = obj.getAsJsonObject().get(k);

		return obj;
	}
	
	public static int getInt(String key) {
		return get(key).getAsInt();
	}
	
	public static String getString(String key) {
		return get(key).getAsString();
	}
	
	private static void load() throws Exception {

		String json = new String(Files.readAllBytes(getFilePath().toFile().toPath()));
		
		JsonParser parser = new JsonParser();
		configuration = parser.parse(json).getAsJsonObject();
	}
	
	public static void createFile() throws Exception {
		createFile(false);
	}

	public static void createFile(boolean replace) throws Exception {
		
		Path filePath = getFilePath();
		
		if (replace)
			Files.deleteIfExists(filePath);
		
		if (!Files.exists(filePath)) {
			
			filePath = Files.createFile(filePath);
			Files.writeString(filePath, getDefault().toString(),
					StandardOpenOption.TRUNCATE_EXISTING);
		}
		
		else {
			
			String content = new String(Files.readAllBytes(filePath));
			
			if (content == null || content.length() < 2) {
				Files.writeString(filePath ,getDefault().toString(),
						StandardOpenOption.TRUNCATE_EXISTING);
			}
		}
		
		load();
	}
	
	private static JsonObject getDefault() throws Exception {
		
		JsonObject generation = new JsonObject();
		generation.addProperty("max", "5");
		
		JsonObject threads = new JsonObject();
		threads.add("generation", generation);
		
		JsonObject application = new JsonObject();
		application.addProperty("version", "0.0.1");
		
		JsonObject directories = new JsonObject();
		directories.addProperty("exports", Paths.get(Setup.getPath().toString(), "exports").toString());
		
		JsonObject images = new JsonObject();
		images.addProperty("default_device", "IPHX");
		images.addProperty("default_case_type", "HC");
		images.addProperty("default_case_color", "CR");
		
		JsonObject localDatabase = new JsonObject();
		localDatabase.addProperty("host", "192.168.20.155");
		localDatabase.addProperty("user", "ecell");
		localDatabase.addProperty("password", "ecell123$%^");
		
		JsonObject ssh = new JsonObject();
		ssh.addProperty("user", "ec2-user");
		ssh.addProperty("host", "ec2-52-24-240-55.us-west-2.compute.amazonaws.com");
		ssh.addProperty("port", 22);

		JsonObject mageDatabase = new JsonObject();
		mageDatabase.addProperty("host", ssh.get("host").getAsString());
		mageDatabase.addProperty("user", "ecell");
		mageDatabase.addProperty("password", "elcell123$%^");
		mageDatabase.addProperty("database", "MagentoDB");
		mageDatabase.addProperty("table_prefix", "");
		
		JsonObject database = new JsonObject();
		database.add("local", localDatabase);
		database.add("mage", mageDatabase);
		
		JsonObject config = new JsonObject();
		config.add("application", application);
		config.add("directories", directories);
		config.add("database", database);
		config.add("threads", threads);
		config.add("images", images);
		config.add("ssh", ssh);
		
		return config;
	}
	
	public static void reset() throws Exception {
		createFile(true);
	}
}
