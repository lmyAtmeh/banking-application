package bankapp;

import bankapp.data.DataSeeder;
import bankapp.data.JsonSeedFileReader;
import bankapp.io.IO;
import bankapp.service.AccountService;
import bankapp.service.BankService;
import bankapp.data.CsvIoSeeder;
import bankapp.data.CsvNioSeeder;
import bankapp.config.AppConfig;
import bankapp.config.AppContext;

import java.util.List;

import bankapp.data.SeedTask;
import bankapp.data.SeedPaths;

public class Main {

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        AppConfig config = AppConfig.fromEnv();
        AppContext appContext = AppContext.getInstance(config);
        BankService bankService = appContext.bankService();
        AccountService accountService = appContext.accountService();

        IO io = new IO();
        List.of(
                new SeedTask(new DataSeeder(bankService, accountService, new JsonSeedFileReader()), SeedPaths.JSON_SEED_DATA),
                new SeedTask(new CsvIoSeeder(bankService, accountService), SeedPaths.CSV_SEED_DATA),
                new SeedTask(new CsvNioSeeder(bankService, accountService), SeedPaths.CSV_SEED_DATA)
        ).forEach(SeedTask::run);


        App app = new App(bankService, accountService, io);
        app.start();
        appContext.databaseConnection().close();


    }


}