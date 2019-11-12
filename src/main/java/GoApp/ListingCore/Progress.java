package GoApp.ListingCore;

import java.time.LocalDateTime;
import java.util.ArrayList;

import JLog2.JLog;

public class Progress {
	
	LocalDateTime start;
	LocalDateTime finish;
	
	final Object progressLock;
	
	int total = 0;
	int progress = 0;
	
	ArrayList<ProgressListener> listeners;

	public Progress(ProgressListener pl) {
		
		progressLock = new Object();
		
		listeners = new ArrayList<>();
		if (pl != null)
			addListener(pl);
	}
	
	public Progress() {
		this(null);
	}

	public synchronized void reset() {
		synchronized (progressLock) {
			total = 0;
			progress = 0;
			movement();
		}
	}
	
	public void addListener(ProgressListener pl) {
		listeners.add(pl);
	}
	
	private void movement() {
		for(ProgressListener pl : listeners)
			pl.progressed(total, progress);
	}
	
	public void done() {
		for(ProgressListener pl : listeners)
			pl.done();
	}
	
	public String getReadable() {
		
		String r = "";
		synchronized (progressLock) {
			r = progress + " of " + total;
		}
		return r;
	}
	
	public String getReadablePercentage() {
		String r = "";
		synchronized (progressLock) {
			r = (((double)progress / (double)total) * 100d) + "%";
		}
		return r;
	}
	
	public int getProgress() {
		return progress;
	}
	
	public int getTotal() {
		return total;
	}
	
	public synchronized void increment(int inc) throws Exception {
		synchronized (progressLock) {
			if ((inc + progress) > total)
				throw new Exception("Progress is greater than Total Progress");
			progress += inc;
			movement();
			
			if (progress == total && total > 0)
				done();
		}

		JLog.fine("Progress: " + getReadablePercentage());
	}
	
	public synchronized void increment() throws Exception {
		increment(1);
	}
	
	public synchronized void incrementTotal(int inc) {
		synchronized (progressLock) {
			total += inc;
			movement();
		}

		JLog.fine("Progress: " + getReadablePercentage());
	}
	
	public synchronized void incrementTotal() {
		incrementTotal(1);
	}
}
