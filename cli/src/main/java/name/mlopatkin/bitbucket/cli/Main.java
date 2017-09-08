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

import name.mlopatkin.bitbucket.api.Bitbucket;
import name.mlopatkin.bitbucket.api.RequestAuthenticator;

import java.util.Optional;

/**
 * Command-line interface to access Bitbucket API. Mostly used for testing library and playing with
 * API.
 */
public class Main {
    /** Application entry point, */
    public static void main(String[] args) throws Exception {
        Optional<Configuration> configurationOpt = Configuration.fromCommandLine(args);
        if (!configurationOpt.isPresent()) {
            System.exit(-1);
        }
        Configuration configuration = configurationOpt.get();

        try (Bitbucket bb = new Bitbucket(
                RequestAuthenticator.createForApplicationPassword(configuration.getUsername(),
                        configuration.getAppPassword()))) {
            bb.getRepository(configuration.getUsername(),
                    configuration.getRepo());
        }
    }
}
