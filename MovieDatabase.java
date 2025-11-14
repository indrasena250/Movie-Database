import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

// Movie class
class Movie implements Serializable {
    private static final long serialVersionUID = 1L;
    private String title;
    private String director;
    private int year;
    private double rating;
    private String imagePath;

    public Movie(String title, String director, int year, double rating, String imagePath) {
        this.title = title;
        this.director = director;
        this.year = year;
        this.rating = rating;
        this.imagePath = imagePath;
    }

    public String getTitle() { return title; }
    public String getDirector() { return director; }
    public int getYear() { return year; }
    public double getRating() { return rating; }
    public String getImagePath() { return imagePath; }

    @Override
    public String toString() {
        return title + " (" + year + ")";
    }
}

// Main GUI class
public class MovieDatabase extends JFrame implements ActionListener {
    private static final String FILE_NAME = "movies.dat";
    private ArrayList<Movie> movieList = new ArrayList<>();

    private JPanel moviePanel;
    private JButton addButton, loadButton, saveButton, clearButton;

    public MovieDatabase() {
        setTitle("Movie Database");
        setSize(950, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        loadMoviesFromFile();

        // Top bar
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBackground(new Color(25, 25, 25));

        JLabel titleLabel = new JLabel("Movie Database");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        topPanel.add(titleLabel);

        addButton = new JButton("➕ Add Movie");
        loadButton = new JButton("📂 Load");
        saveButton = new JButton("💾 Save");
        clearButton = new JButton("🧹 Clear All");

        for (JButton btn : new JButton[]{addButton, loadButton, saveButton, clearButton}) {
            btn.setBackground(new Color(60, 60, 60));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            topPanel.add(btn);
            btn.addActionListener(this);
        }

        add(topPanel, BorderLayout.NORTH);

        // Movie display area (scrollable)
        moviePanel = new JPanel();
        moviePanel.setLayout(new WrapLayout(FlowLayout.LEFT, 15, 15));
        moviePanel.setBackground(new Color(20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(moviePanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        refreshMovieDisplay();
    }

    // Add new movie
    private void addMovieDialog() {
        JTextField titleField = new JTextField();
        JTextField directorField = new JTextField();
        JTextField yearField = new JTextField();
        JTextField ratingField = new JTextField();
        JTextField imagePathField = new JTextField();

        JButton browseBtn = new JButton("Browse Image");
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                imagePathField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.add(new JLabel("Movie Title:")); panel.add(titleField);
        panel.add(new JLabel("Director:")); panel.add(directorField);
        panel.add(new JLabel("Year:")); panel.add(yearField);
        panel.add(new JLabel("Rating (out of 10):")); panel.add(ratingField);
        panel.add(new JLabel("Poster Image:")); panel.add(imagePathField);
        panel.add(new JLabel("")); panel.add(browseBtn);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Movie", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Movie m = new Movie(
                    titleField.getText(),
                    directorField.getText(),
                    Integer.parseInt(yearField.getText()),
                    Double.parseDouble(ratingField.getText()),
                    imagePathField.getText()
                );
                movieList.add(m);
                refreshMovieDisplay();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Invalid input: " + ex.getMessage());
            }
        }
    }

    // Display movie cards
    private void refreshMovieDisplay() {
        moviePanel.removeAll();

        for (Movie movie : movieList) {
            JPanel card = new JPanel();
            card.setLayout(new BorderLayout());
            card.setPreferredSize(new Dimension(180, 280));
            card.setBackground(new Color(40, 40, 40));
            card.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

            JLabel imgLabel;
            if (movie.getImagePath() != null && new File(movie.getImagePath()).exists()) {
                ImageIcon icon = new ImageIcon(movie.getImagePath());
                Image img = icon.getImage().getScaledInstance(180, 220, Image.SCALE_SMOOTH);
                imgLabel = new JLabel(new ImageIcon(img));
            } else {
                imgLabel = new JLabel("No Image", SwingConstants.CENTER);
                imgLabel.setForeground(Color.GRAY);
                imgLabel.setPreferredSize(new Dimension(180, 220));
            }
            card.add(imgLabel, BorderLayout.CENTER);

            JLabel titleLabel = new JLabel("<html><center>" + movie.getTitle() + "<br>(" + movie.getYear() + ")</center></html>", SwingConstants.CENTER);
            titleLabel.setForeground(Color.WHITE);
            card.add(titleLabel, BorderLayout.SOUTH);

            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showMovieDetails(movie);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setBackground(new Color(60, 60, 60));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    card.setBackground(new Color(40, 40, 40));
                }
            });

            moviePanel.add(card);
        }

        moviePanel.revalidate();
        moviePanel.repaint();
    }

    // Show full movie details
    private void showMovieDetails(Movie movie) {
        JOptionPane.showMessageDialog(this,
                "🎬 " + movie.getTitle() +
                "\n🎥 Director: " + movie.getDirector() +
                "\n📅 Year: " + movie.getYear() +
                "\n⭐ Rating: " + movie.getRating() + "/10",
                "Movie Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Save movies
    private void saveMoviesToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(movieList);
            JOptionPane.showMessageDialog(this, "💾 Movies saved!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "❌ Error saving: " + ex.getMessage());
        }
    }

    // Load movies
    @SuppressWarnings("unchecked")
    private void loadMoviesFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            movieList = (ArrayList<Movie>) ois.readObject();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "⚠️ Error loading movies: " + ex.getMessage());
        }
    }

    // Clear all movies
    private void clearMovies() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete all movies?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            movieList.clear();
            refreshMovieDisplay();
        }
    }

    // Button actions
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == addButton) addMovieDialog();
        else if (src == loadButton) { loadMoviesFromFile(); refreshMovieDisplay(); }
        else if (src == saveButton) saveMoviesToFile();
        else if (src == clearButton) clearMovies();
    }

    // Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieDatabase().setVisible(true));
    }
}

/**
 * Utility layout for wrapping movie cards
 */
class WrapLayout extends FlowLayout {
    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return layoutSize(target, true);
    }

    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int targetWidth = target.getWidth() == 0 ? 900 : target.getWidth();
            int hgap = getHgap(), vgap = getVgap();
            Insets insets = target.getInsets();
            int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);

            int x = 0, y = insets.top, rowHeight = 0;
            for (Component comp : target.getComponents()) {
                if (comp.isVisible()) {
                    Dimension d = preferred ? comp.getPreferredSize() : comp.getMinimumSize();
                    if (x == 0 || (x + d.width) <= maxWidth) {
                        x += d.width + hgap;
                        rowHeight = Math.max(rowHeight, d.height);
                    } else {
                        x = d.width + hgap;
                        y += rowHeight + vgap;
                        rowHeight = d.height;
                    }
                }
            }
            y += rowHeight + vgap + insets.bottom;
            return new Dimension(targetWidth, y);
        }
    }
}
