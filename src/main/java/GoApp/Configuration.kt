@file:JvmName("Konfiguration")

package GoApp

import com.google.gson.JsonElement
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files
import com.google.gson.JsonParser
import java.nio.file.StandardOpenOption
import com.google.gson.JsonObject

object Configuration {
	
    val CONFIGURATION_FILENAME : String = "config.json";
	var configurationIsSet : Boolean = false;
	var configuration : JsonElement = JsonObject();
	
	
	fun getFilePath() : Path {
		return Paths.get(Setup.getPath().toString(), CONFIGURATION_FILENAME);
	}

	fun isReady() : Boolean {
		
		val filePath : Path = getFilePath();

		if (!filePath.toFile().exists())
			return false;
		
		if (!configurationIsSet)
			return false;
		
		return true;
	}
	
	fun get(key:String) : JsonElement {
		
		val keys: Array<String> = key.split("\\.").toTypedArray();
		var obj: JsonElement = configuration;
		
		for (k: String in keys)
			obj = obj.getAsJsonObject().get(k);

		return obj;
	}
	
	fun getInt(key: String): Int {
		return get(key).getAsInt();
	}
	
	fun getString(key: String): String {
		return get(key).getAsString();
	}
	
	fun load() {

		val json:String = Files.readAllBytes(getFilePath().toFile().toPath()).toString();
		
		val parser:JsonParser = JsonParser();
		
		configuration = parser.parse(json).getAsJsonObject();
		configurationIsSet = true;
	}
	
	fun createFile() {
		createFile(false);
	}

	fun createFile(replace:Boolean) {
		
		var filePath:Path = getFilePath();
		
		if (replace)
			Files.deleteIfExists(filePath);
		
		if (!Files.exists(filePath)) {
			
			filePath = Files.createFile(filePath);
			Files.writeString(filePath, getDefault().toString(),
					StandardOpenOption.TRUNCATE_EXISTING);
		}
		
		else {
			
			var bytesStr:ByteArray = Files.readAllBytes(filePath);
			val content:String = bytesStr.toString();
			
			if (content.length < 2) {
				Files.writeString(filePath ,getDefault().toString(),
						StandardOpenOption.TRUNCATE_EXISTING);
			}
		}
		
		load();
	}
	
	private fun getDefault():JsonObject {
		
		var generation:JsonObject = JsonObject();
		generation.addProperty("max", "5");
		
		var threads:JsonObject = JsonObject();
		threads.add("generation", generation);
		
		var application:JsonObject = JsonObject();
		application.addProperty("version", "0.0.1");
		
		var directories:JsonObject = JsonObject();
		directories.addProperty("exports", Paths.get(Setup.getPath().toString(), "exports").toString());
		
		var localDatabase:JsonObject = JsonObject();
		localDatabase.addProperty("host", "192.168.20.60");
		localDatabase.addProperty("user", "ecell");
		localDatabase.addProperty("password", "ecell123$%^");
		
		var ssh:JsonObject = JsonObject();
		ssh.addProperty("user", "ec2-user");
		ssh.addProperty("host", "ec2-52-24-240-55.us-west-2.compute.amazonaws.com");
		ssh.addProperty("port", 22);

		var mageDatabase:JsonObject = JsonObject();
		mageDatabase.addProperty("host", ssh.get("host").getAsString());
		mageDatabase.addProperty("user", "ecell");
		mageDatabase.addProperty("password", "elcell123$%^");
		mageDatabase.addProperty("database", "MagentoDB");
		mageDatabase.addProperty("table_prefix", "");
		
		var database:JsonObject = JsonObject();
		database.add("local", localDatabase);
		database.add("mage", mageDatabase);
		
		var config:JsonObject = JsonObject();
		config.add("application", application);
		config.add("directories", directories);
		config.add("database", database);
		config.add("threads", threads);
		config.add("ssh", ssh);
		
		return config;
	}
	
	fun reset() {
		createFile(true);
	}
	
}