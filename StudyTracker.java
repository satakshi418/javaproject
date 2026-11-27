import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class StudyTracker extends Frame {

    // ---------- DATA ----------
    ArrayList<Double> hoursList = new ArrayList<>();    // hours of each session
    ArrayList<Boolean> doneList = new ArrayList<>();    // completed or not
    int goal = 4;                                       // daily goal in hours

    // ---------- AWT COMPONENTS ----------
    CardLayout cards = new CardLayout();
    Panel screens = new Panel(cards);                   // holds both screens
    Choice subject = new Choice();                      // drop-down
    TextField topic = new TextField();
    TextField hours = new TextField();
    Checkbox done = new Checkbox("Completed");
    List list = new List();                             // list of sessions
    Label message = new Label("");                      // error messages
    Label totalLabel = new Label();
    Label sessionsLabel = new Label();
    Label doneLabel = new Label();
    Label goalLabel = new Label();
    Bar bar = new Bar();                                // progress bar
    Scrollbar goalBar = new Scrollbar(Scrollbar.HORIZONTAL, 4, 1, 1, 13);

    // ---------- WINDOW SETUP ----------
    StudyTracker() {
        super("Study Tracker");
        setSize(480, 500);
        setLayout(new BorderLayout(5, 5));
        setBackground(new Color(240, 244, 250));

        // Menu bar: File -> Clear All, Exit
        MenuBar menuBar = new MenuBar();
        Menu file = new Menu("File");
        MenuItem clear = new MenuItem("Clear All");
        MenuItem exit = new MenuItem("Exit");
        file.add(clear);
        file.add(exit);
        menuBar.add(file);
        setMenuBar(menuBar);
        clear.addActionListener(e -> clearAll());
        exit.addActionListener(e -> System.exit(0));

        // Header: title + two navigation buttons
        Label title = new Label("Study Tracker", Label.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 60, 120));
        Button trackerBtn = new Button("Tracker");
        Button summaryBtn = new Button("Summary");
        Panel nav = new Panel(new FlowLayout());
        nav.add(trackerBtn);
        nav.add(summaryBtn);
        Panel header = new Panel(new GridLayout(2, 1));
        header.add(title);
        header.add(nav);

        trackerBtn.addActionListener(e -> cards.show(screens, "tracker"));
        summaryBtn.addActionListener(e -> {
            updateSummary();
            cards.show(screens, "summary");
        });

        // CardLayout: two screens, only one is visible at a time
        screens.add(trackerScreen(), "tracker");
        screens.add(summaryScreen(), "summary");

        add(header, BorderLayout.NORTH);
        add(screens, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
        updateSummary();
        setVisible(true);
    }

    // ---------- SCREEN 1: TRACKER ----------
    Panel trackerScreen() {
        subject.add("Math");
        subject.add("Science");
        subject.add("English");
        subject.add("Computer");
        subject.add("Other");

        // GridLayout: neat form with labels on the left, inputs on the right
        Panel form = new Panel(new GridLayout(4, 2, 5, 5));
        form.add(new Label("Subject:"));
        form.add(subject);
        form.add(new Label("Topic:"));
        form.add(topic);
        form.add(new Label("Hours studied:"));
        form.add(hours);
        form.add(new Label(""));
        form.add(done);

        Button add = new Button("Add Session");
        Button remove = new Button("Remove Selected");
        add.setBackground(new Color(60, 130, 200));
        add.setForeground(Color.WHITE);
        add.addActionListener(e -> addSession());
        remove.addActionListener(e -> removeSession());
        Panel buttons = new Panel(new FlowLayout());
        buttons.add(add);
        buttons.add(remove);

        Panel upper = new Panel(new BorderLayout());
        upper.add(form, BorderLayout.CENTER);
        upper.add(buttons, BorderLayout.SOUTH);

        message.setForeground(Color.RED);

        Panel p = new Panel(new BorderLayout(5, 5));
        p.add(upper, BorderLayout.NORTH);
        p.add(list, BorderLayout.CENTER);
        p.add(message, BorderLayout.SOUTH);
        return p;
    }

    // ---------- SCREEN 2: SUMMARY ----------
    Panel summaryScreen() {
        Panel stats = new Panel(new GridLayout(5, 1, 5, 5));
        stats.setFont(new Font("Arial", Font.PLAIN, 16));
        stats.add(totalLabel);
        stats.add(sessionsLabel);
        stats.add(doneLabel);
        stats.add(goalLabel);
        stats.add(bar);

        Panel goalPanel = new Panel(new GridLayout(2, 1));
        goalPanel.add(new Label("Set your daily goal (slide the bar):"));
        goalPanel.add(goalBar);
        goalBar.addAdjustmentListener(e -> {
            goal = goalBar.getValue();
            updateSummary();
        });

        Panel p = new Panel(new BorderLayout(5, 5));
        p.add(stats, BorderLayout.CENTER);
        p.add(goalPanel, BorderLayout.SOUTH);
        return p;
    }

    // ---------- FEATURES ----------
    void addSession() {
        try {
            double h = Double.parseDouble(hours.getText());
            if (topic.getText().trim().isEmpty() || h <= 0) {
                message.setText("Enter a topic and hours greater than 0.");
                return;
            }
            String status = done.getState() ? "Done" : "Pending";
            list.add(subject.getSelectedItem() + " | " + topic.getText() + " | " + h + " hrs | " + status);
            hoursList.add(h);
            doneList.add(done.getState());
            topic.setText("");
            hours.setText("");
            done.setState(false);
            message.setText("");
            updateSummary();
        } catch (NumberFormatException ex) {
            message.setText("Hours must be a number.");
        }
    }

    void removeSession() {
        int i = list.getSelectedIndex();                // -1 if nothing is selected
        if (i < 0) {
            message.setText("Select a session to remove.");
            return;
        }
        list.remove(i);
        hoursList.remove(i);
        doneList.remove(i);
        message.setText("");
        updateSummary();
    }

    void clearAll() {
        list.removeAll();
        hoursList.clear();
        doneList.clear();
        updateSummary();
    }

    // Recalculates totals and refreshes the Summary screen
    void updateSummary() {
        double total = 0;
        for (double h : hoursList) total += h;
        int completed = 0;
        for (boolean d : doneList) if (d) completed++;

        totalLabel.setText("Total hours studied: " + String.format("%.1f", total));
        sessionsLabel.setText("Total sessions: " + hoursList.size());
        doneLabel.setText("Completed sessions: " + completed);
        goalLabel.setText("Daily goal: " + goal + " hrs  (" + (int) Math.min(100, total / goal * 100) + "% reached)");
        bar.total = total;
        bar.repaint();
    }

    // Canvas: draws a green progress bar based on hours studied vs. goal
    class Bar extends Canvas {
        double total = 0;

        public void paint(Graphics g) {
            int filled = (int) (getWidth() * Math.min(1, total / goal));
            g.setColor(new Color(60, 160, 90));
            g.fillRect(0, 0, filled, getHeight());
            g.setColor(Color.GRAY);
            g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        }
    }

    public static void main(String[] args) {
        new StudyTracker();
    }
}
