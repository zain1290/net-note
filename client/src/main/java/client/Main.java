/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client;

import static com.google.inject.Guice.createInjector;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.ListResourceBundle;
import java.util.Map;

import client.scenes.EditCollectionCtrl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Injector;

import client.languages.en;
import client.languages.nl;
import client.languages.de;

import client.scenes.AddNoteCtrl;
import client.scenes.MainCtrl;
import client.scenes.NoteOverviewCtrl;
import client.utils.ServerUtils;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class Main extends Application {

	private static final Injector INJECTOR = createInjector(new MyModule());
	private static final MyFXML FXML = new MyFXML(INJECTOR);
	public ListResourceBundle language = new en();

	public static void main(String[] args) {
		launch();
	}

	@Override
	public void start(Stage primaryStage) {
		startProgram(primaryStage);
	}

	void startProgram(Stage stage){
		var server = getServer();

		var serverUtils = INJECTOR.getInstance(ServerUtils.class);
		if (!serverUtils.isServerAvailable(server)) {
			var msg = "Server needs to be started before the client, but it does not seem to be available. Shutting down.";
			System.err.println(msg);
			return;
		}

		startLanguage();

        var mainCtrl = INJECTOR.getInstance(MainCtrl.class);
		mainCtrl.resources = language;
		mainCtrl.restart = () -> {
			mainCtrl.overviewCtrl.scheduler.stop();
			startProgram(stage);
		};

		var overview = FXML.load(NoteOverviewCtrl.class, language, "client", "scenes", "NoteOverview.fxml");
		var add = FXML.load(AddNoteCtrl.class, language, "client", "scenes", "AddNote.fxml");
		var editCollection = FXML.load(EditCollectionCtrl.class, language, "client", "scenes", "EditCollection.fxml");

		mainCtrl.initialize(stage, overview, add, editCollection);
	}

	/**
	 * Get the server
	 * @return the server url as a string
	 */
	// This method may be expanded to ask user for a non-hardcoded server.
	private String getServer(){
		return "http://localhost:8080/";
	}

	/**
	 * Start the language
	 */
	private void startLanguage(){
		ObjectMapper objectMapper = new ObjectMapper();

		File language_config_file = new File("src/main/resources/files/saved_language.json");

		try {
			if (language_config_file.createNewFile()) {
				Map<String, String> language_config = new HashMap<>();
				language_config.put("language", "en");

				ObjectMapper objectmapper = new ObjectMapper();

				try {
					objectmapper.writeValue(language_config_file, language_config);
				} catch (IOException e1) {
					var alert = new Alert(Alert.AlertType.ERROR);
					alert.initModality(Modality.APPLICATION_MODAL);
					alert.setContentText("Error encountered while saving your preferences and configuration.\nWe do not know exactly why.");
					alert.showAndWait();
				}
			} else {
                var language_config = objectMapper.readValue(language_config_file, Map.class);
				String language_string = (String) language_config.get("language");
				switch (language_string) {
					case "en":
						language = new en();
						break;
					case "nl":
						language = new nl();
						break;
					case "de":
						language = new de();
						break;
				}
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}