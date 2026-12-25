
import javax.swing.*;
import java.awt.*;

public class OnlineExaminationSystem extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JTextField usernameField;
    private JPasswordField loginPasswordField;

    private JTextField displayNameField;
    private JPasswordField newPasswordField;

    private JLabel welcomeLabel;
    private JLabel timerLabel;
    private JLabel questionNumberLabel;
    private JLabel questionLabel;

    private JPanel optionsPanel;
    private ButtonGroup optionGroup;

    private JButton previousButton;
    private JButton nextButton;

    private Timer examTimer;

    private int timeLeft = 30 * 60;
    private long startTime;

    private int currentQuestion = 0;
    private int[] answers;

    private String displayName = "Student";
    private String password = "1234";

    private boolean examRunning = false;

    private final Question[] questions = {
        new Question(
            "Which language is used for Android development?",
            new String[]{"Java", "HTML", "CSS", "SQL"}, 0
        ),
        new Question(
            "Which keyword is used to inherit a class in Java?",
            new String[]{"implements", "extends", "import", "static"}, 1
        ),
        new Question(
            "Which method is the entry point of a Java program?",
            new String[]{"start()", "run()", "main()", "init()"}, 2
        ),
        new Question(
            "Which collection stores elements dynamically?",
            new String[]{"ArrayList", "int", "String", "char"}, 0
        ),
        new Question(
            "Which component is used to create a Java GUI?",
            new String[]{"Scanner", "Swing", "Random", "Thread"}, 1
        )
    };

    public OnlineExaminationSystem() {

        setTitle("Online Examination System");
        setSize(750, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {

                if (examRunning) {
                    int choice = JOptionPane.showConfirmDialog(
                        OnlineExaminationSystem.this,
                        "Are you sure you want to quit the exam?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_OPTION
                    );

                    if (choice == JOptionPane.YES_OPTION) {
                        examTimer.stop();
                        examRunning = false;
                        dispose();
                    }

                } else {
                    dispose();
                }
            }
        });

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createProfilePanel(), "PROFILE");
        mainPanel.add(createExamPanel(), "EXAM");

        add(mainPanel);

        cardLayout.show(mainPanel, "LOGIN");
        setVisible(true);
    }

    // LOGIN SCREEN
    private JPanel createLoginPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(235, 242, 250));

        JPanel form = new JPanel(new GridLayout(6, 1, 10, 10));
        form.setPreferredSize(new Dimension(320, 280));
        form.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel(
            "ONLINE EXAMINATION SYSTEM",
            SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 20));

        usernameField = new JTextField();
        loginPasswordField = new JPasswordField();

        JButton loginButton = new JButton("Login");

        form.add(title);
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(loginPasswordField);
        form.add(loginButton);

        loginButton.addActionListener(e -> login());

        panel.add(form);
        return panel;
    }

    private void login() {

        String username = usernameField.getText().trim();
        String enteredPassword =
            new String(loginPasswordField.getPassword());

        if (username.equals("student")
                && enteredPassword.equals(password)) {

            cardLayout.show(mainPanel, "PROFILE");

        } else {
            JOptionPane.showMessageDialog(
                this,
                "Invalid username or password!",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // PROFILE UPDATE SCREEN
    private JPanel createProfilePanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(235, 242, 250));

        JPanel form = new JPanel(new GridLayout(6, 1, 10, 10));
        form.setPreferredSize(new Dimension(350, 300));
        form.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel(
            "UPDATE YOUR PROFILE",
            SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 20));

        displayNameField = new JTextField(displayName);
        newPasswordField = new JPasswordField(password);

        JButton updateButton = new JButton("Update Profile");
        JButton startButton = new JButton("Start Exam");

        form.add(title);
        form.add(new JLabel("Display Name:"));
        form.add(displayNameField);
        form.add(new JLabel("New Password:"));
        form.add(newPasswordField);
        form.add(updateButton);

        JPanel wrapper = new JPanel(new BorderLayout(5, 10));
        wrapper.add(form, BorderLayout.CENTER);
        wrapper.add(startButton, BorderLayout.SOUTH);

        updateButton.addActionListener(e -> updateProfile());
        startButton.addActionListener(e -> startExam());

        panel.add(wrapper);
        return panel;
    }

    private void updateProfile() {

        String newName = displayNameField.getText().trim();
        String newPasswordValue =
            new String(newPasswordField.getPassword());

        if (newName.isEmpty() || newPasswordValue.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please fill in all profile details."
            );
            return;
        }

        displayName = newName;
        password = newPasswordValue;

        JOptionPane.showMessageDialog(
            this, "Profile updated successfully!"
        );
    }

    // EXAM SCREEN
    private JPanel createExamPanel() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel topPanel = new JPanel(new BorderLayout());

        welcomeLabel = new JLabel("Welcome, Student");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));

        timerLabel = new JLabel("Time Left: 30:00");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        timerLabel.setForeground(Color.RED);

        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(timerLabel, BorderLayout.EAST);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 20));

        questionNumberLabel = new JLabel("Question 1");
        questionNumberLabel.setFont(new Font("Arial", Font.BOLD, 16));

        questionLabel = new JLabel();
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 18));

        optionsPanel = new JPanel();
        optionsPanel.setLayout(
            new BoxLayout(optionsPanel, BoxLayout.Y_AXIS)
        );

        centerPanel.add(questionNumberLabel, BorderLayout.NORTH);

        JPanel questionArea = new JPanel(new BorderLayout(10, 20));
        questionArea.add(questionLabel, BorderLayout.NORTH);
        questionArea.add(optionsPanel, BorderLayout.CENTER);

        centerPanel.add(questionArea, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 10)
        );

        previousButton = new JButton("Previous");
        nextButton = new JButton("Next");
        JButton submitButton = new JButton("Submit Exam");

        bottomPanel.add(previousButton);
        bottomPanel.add(nextButton);
        bottomPanel.add(submitButton);

        previousButton.addActionListener(e -> {
            saveAnswer();
            if (currentQuestion > 0) {
                currentQuestion--;
                showQuestion();
            }
        });

        nextButton.addActionListener(e -> {
            saveAnswer();
            if (currentQuestion < questions.length - 1) {
                currentQuestion++;
                showQuestion();
            }
        });

        submitButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to submit the exam?",
                "Confirm Submission",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                saveAnswer();
                submitExam(false);
            }
        });

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void startExam() {

        answers = new int[questions.length];

        for (int i = 0; i < answers.length; i++) {
            answers[i] = -1;
        }

        currentQuestion = 0;
        timeLeft = 30 * 60;
        startTime = System.currentTimeMillis();
        examRunning = true;

        welcomeLabel.setText("Welcome, " + displayName);

        cardLayout.show(mainPanel, "EXAM");
        showQuestion();

        examTimer = new Timer(1000, e -> {

            timeLeft--;

            int minutes = timeLeft / 60;
            int seconds = timeLeft % 60;

            timerLabel.setText(String.format(
                "Time Left: %02d:%02d", minutes, seconds
            ));

            if (timeLeft <= 0) {
                examTimer.stop();
                saveAnswer();

                JOptionPane.showMessageDialog(
                    this,
                    "Time is over! Your exam will be submitted."
                );

                submitExam(true);
            }
        });

        examTimer.start();
    }

    private void showQuestion() {

        Question question = questions[currentQuestion];

        questionNumberLabel.setText(
            "Question " + (currentQuestion + 1)
                + " of " + questions.length
        );

        questionLabel.setText("<html><body style='width:500px'>"
                + question.text + "</body></html>");

        optionsPanel.removeAll();
        optionGroup = new ButtonGroup();

        for (int i = 0; i < question.options.length; i++) {

            final int optionIndex = i;

            JRadioButton optionButton =
                new JRadioButton(question.options[i]);

            optionButton.setFont(new Font("Arial", Font.PLAIN, 16));

            if (answers[currentQuestion] == i) {
                optionButton.setSelected(true);
            }

            optionButton.addActionListener(e -> {
                answers[currentQuestion] = optionIndex;
            });

            optionGroup.add(optionButton);
            optionsPanel.add(optionButton);
        }

        previousButton.setEnabled(currentQuestion > 0);
        nextButton.setEnabled(currentQuestion < questions.length - 1);

        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private void saveAnswer() {
    }

    private void submitExam(boolean automatic) {

        if (!examRunning) {
            return;
        }

        examRunning = false;
        examTimer.stop();

        int score = 0;

        StringBuilder resultDetails = new StringBuilder();

        resultDetails.append(
            "<html><body style='width:550px'>"
        );

        for (int i = 0; i < questions.length; i++) {

            Question question = questions[i];

            resultDetails.append("<br><b>Question ")
                .append(i + 1).append(":</b> ")
                .append(question.text).append("<br>");

            if (answers[i] == question.correctAnswer) {

                score++;

                resultDetails.append(
                    "<font color='green'>Correct Answer</font><br>"
                );

            } else if (answers[i] == -1) {

                resultDetails.append(
                    "<font color='gray'>Not Answered</font><br>"
                );

            } else {

                resultDetails.append(
                    "<font color='red'>Incorrect</font><br>"
                );
            }

            resultDetails.append("Your Answer: ");

            if (answers[i] == -1) {
                resultDetails.append("Not Answered");
            } else {
                resultDetails.append(
                    question.options[answers[i]]
                );
            }

            resultDetails.append("<br>Correct Answer: ")
                .append(question.options[question.correctAnswer])
                .append("<br><br>");
        }

        long elapsedSeconds =
            (System.currentTimeMillis() - startTime) / 1000;

        long minutes = elapsedSeconds / 60;
        long seconds = elapsedSeconds % 60;

        String timeTaken = String.format(
            "%02d minutes %02d seconds", minutes, seconds
        );

        JLabel scoreLabel = new JLabel(
            "Score: " + score + " out of " + questions.length
        );
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel timeLabel = new JLabel("Time Taken: " + timeTaken);

        JLabel submissionLabel = new JLabel(
            automatic ? "Automatically Submitted" : "Exam Submitted"
        );

        JPanel resultPanel = new JPanel(new BorderLayout(10, 10));
        resultPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JPanel heading = new JPanel(new GridLayout(3, 1, 5, 5));
        heading.add(scoreLabel);
        heading.add(timeLabel);
        heading.add(submissionLabel);

        JEditorPane details = new JEditorPane(
            "text/html",
            resultDetails.append("</body></html>").toString()
        );
        details.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(details);

        JButton logoutButton = new JButton("Logout");

        logoutButton.addActionListener(e -> logout());

        resultPanel.add(heading, BorderLayout.NORTH);
        resultPanel.add(scrollPane, BorderLayout.CENTER);
        resultPanel.add(logoutButton, BorderLayout.SOUTH);

        mainPanel.add(resultPanel, "RESULT");
        cardLayout.show(mainPanel, "RESULT");
    }

    private void logout() {

        if (examTimer != null) {
            examTimer.stop();
        }

        examRunning = false;

        usernameField.setText("");
        loginPasswordField.setText("");

        cardLayout.show(mainPanel, "LOGIN");
    }

    static class Question {

        String text;
        String[] options;
        int correctAnswer;

        Question(String text, String[] options, int correctAnswer) {
            this.text = text;
            this.options = options;
            this.correctAnswer = correctAnswer;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new OnlineExaminationSystem()
        );
    }
}
