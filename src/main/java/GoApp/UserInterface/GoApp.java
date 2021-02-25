package GoApp.UserInterface;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import GoApp.Setup;
import GoApp.ListingCore.Model.Price;
import JLog2.JLog;
import JLog2.Level;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GoApp extends Application {
	
	public static ArrayList<Runnable> onUiLoad = new ArrayList<>();
	public static ArrayList<Runnable> onUiStop = new ArrayList<>();

	private static ExecutorService executor;

	public static synchronized ExecutorService getExecutor() {
		
		if (executor != null && !executor.isShutdown())
			return executor;
		
		// executor = Executors.newWorkStealingPool();
		executor = Executors.newCachedThreadPool();
		return executor;
	}
	
	public static void main(String[] args) {
		
		Application.launch(args);
	}
	
	private void bootstrap() {

		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");  
		LocalDateTime now = LocalDateTime.now();  
		
		Path logFile = Paths.get(Setup.getPath().toString(), "logs", dtf.format(now), "log.log");
		JLog.setLogFile(logFile);
		JLog.setLevel(Level.FINE);
//		JLog.enableLogTrace(true);
		
		onUiLoad.add(new Runnable() {
			public void run() {
				Price.setLoadAllCurrencies(true);
			}
		});
	}
	
	@Override
	public void stop() {
		
        for (Runnable runnable : onUiStop) {
        	runnable.run();
        }
	}
	
	@Override
	public void start(Stage primaryStage) throws Exception {
		
		Setup.prepare();
		bootstrap();
		init();

        primaryStage.getProperties().put("StageName", "Primary");
        primaryStage.setScene(new Scene(new MainTabs()));
        
        primaryStage.setWidth(820);
        primaryStage.setHeight(540);
        primaryStage.setResizable(false);
        
        primaryStage.setTitle("GoApp");
        primaryStage.show();
        
        Thread runnablesThread = new Thread() {
        	@Override
        	public void run() {
        		
        		try { TimeUnit.SECONDS.sleep(1); }
        		catch (Exception exc) {
        			JLog.printStackTrace(exc);
        			return;
        		}
        		
                for (Runnable runnable : onUiLoad) {
                	runnable.run();
                }
        	}
        };
        
        runnablesThread.start();
	}

}
