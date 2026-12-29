package bankapp.data;

public record SeedTask(Seeder seeder, String filePath) {
    public void run() {
        seeder.seed(filePath);
    }
}