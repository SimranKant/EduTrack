import dao.AssignmentDao;
import dao.SubmissionDao;
import javafx.application.Application;
import javafx.stage.Stage;
import threads.DeadlineMonitorThread;
import ui.ViewNavigator;
import util.DBConnection;

/**
 * Main application entry point for Digital Assignment Submission Tracker (PAMCA502).
 * Pure Java UI — no FXML/XML used.
 */
public class Main extends Application {

    private DeadlineMonitorThread monitorThread;

    @Override
    public void init() throws Exception {
        super.init();
        System.out.println("[Main] Initializing SQLite database at db/tracker.db...");
        DBConnection.initializeDatabase();

        System.out.println("[Main] Starting DeadlineMonitorThread in background...");
        monitorThread = new DeadlineMonitorThread(new SubmissionDao(), new AssignmentDao());
        monitorThread.start();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        ViewNavigator.setPrimaryStage(primaryStage);
        primaryStage.setOnCloseRequest(e -> stopMonitoring());
        ViewNavigator.showLogin();
    }

    @Override
    public void stop() throws Exception {
        stopMonitoring();
        super.stop();
    }

    private void stopMonitoring() {
        if (monitorThread != null) {
            monitorThread.stopMonitoring();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
