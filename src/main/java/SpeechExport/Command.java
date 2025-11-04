package SpeechExport;


import java.util.ArrayList;
import java.util.List;

/**
 * @author Memet
 * Diese Klasse stellt die Struktur eines LaTex Befehls da. Der Aufbau ist wie folgt: \befehlsName[options]{args}
 * Diese kann dann von der SpeechToTex Klasse genutzt werden um LaTex code zu generieren.
 */

public class Command {
    String name;
    List<String> options;
    List<String> args;
    StringBuilder command;

    public Command(String name, String...args){
        this.name = name;
        this.options = new ArrayList<>();
        this.args = new ArrayList<>();
        for(String arg : args){
            this.args.add(arg);
        }
    }

    public Command addOption(String option){
        options.add(option);
        return this;
    }

    public void options(String... options){
        for(String option : options){
            this.options.add(option);
        }
    }

    /**
     * Gibt LaTex Darstellung als String zurück
     * @return
     */
    @Override
    public String toString() {
        if(command == null){
            command = new StringBuilder();
            command.append("\\"+name);

            if(name.equals("begin") || name.equals("end")){
                command.append(" ");
            }
            else if(options.isEmpty()){
                command.append("");
            }
            else{
                command.append("[" + String.join(", ", options) + "]");
            }
            for(String arg : args){
                command.append("{" + arg + "}");
            }
            command.append("\n");
        }
        return command.toString();
    }
}
