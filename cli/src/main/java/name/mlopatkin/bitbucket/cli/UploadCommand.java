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

import name.mlopatkin.bitbucket.api.Bitbucket;

import java.io.File;

/**
 * This command uploads a file to the Bitbucket.
 */
public class UploadCommand implements Command {

    @Argument(required = true, usage = "A file to upload into Bitbucket")
    private File mFile;

    @Override
    public void execute(Bitbucket bb, Configuration config) throws Exception {
        bb.getRepository(config.getUsername(), config.getRepo()).addDownloadFromFile(mFile).get();
    }
}
