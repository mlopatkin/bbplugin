/*
 * Copyright 2017 Mikhail Lopatkin
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package name.mlopatkin.bitbucket.cli;

import org.kohsuke.args4j.Argument;
import org.kohsuke.args4j.CmdLineException;
import org.kohsuke.args4j.CmdLineParser;
import org.kohsuke.args4j.Option;
import org.kohsuke.args4j.spi.SubCommand;
import org.kohsuke.args4j.spi.SubCommandHandler;
import org.kohsuke.args4j.spi.SubCommands;

import java.util.Optional;

/**
 * Command-line configuration.
 */
public class Configuration {
    @Option(name = "-u", usage = "username", required = true)
    private String mUsername;

    @Option(name = "-p", usage = "password", required = true)
    private String mAppPassword;

    @Option(name = "-r", usage = "repository name", required = true)
    private String mRepo;

    @Argument(required = true, handler = SubCommandHandler.class)
    @SubCommands({@SubCommand(name = "upload", impl = UploadCommand.class)})
    private Command mCommand;

    private Configuration() {
    }

    /**
     * Creates Configuration from command-line arguments. If the arguments are invalid the method
     * prints usage info on stderr and returns empty Optional.
     *
     * @param args the command-line arguments
     * @return the configuration or empty optional if arguments are invalid
     */
    public static Optional<Configuration> fromCommandLine(String[] args) {
        Configuration configuration = new Configuration();
        CmdLineParser parser = new CmdLineParser(configuration);
        try {
            parser.parseArgument(args);
            return Optional.of(configuration);
        } catch (CmdLineException e) {
            System.err.println(e.getMessage());
            parser.printUsage(System.err);
            return Optional.empty();
        }
    }

    public String getUsername() {
        return mUsername;
    }

    public String getAppPassword() {
        return mAppPassword;
    }

    public String getRepo() {
        return mRepo;
    }

    public Command getCommand() {
        return mCommand;
    }
}
