package GoApp.ListingCore;

public interface ProgressListener {

	void progressed(int total, int progress);
	void done();
}
