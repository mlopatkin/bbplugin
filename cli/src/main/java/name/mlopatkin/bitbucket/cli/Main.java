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

import name.mlopatkin.bitbucket.cli.signin.SigninFlow;

import java.util.Scanner;

public class Main {
    private static final String CLIENT_ID = "????";

    public static void main(String[] args) throws Exception {
        System.out
                .printf("Open https://bitbucket" +
                                ".org/site/oauth2/authorize?client_id=%s&response_type=code in " +
                                "your browser and type in the code:",
                        CLIENT_ID);
        String code = new Scanner(System.in).next().trim();

        SigninFlow signinFlow = new SigninFlow(CLIENT_ID, "????");

        System.out.println(signinFlow.getAccessTokenForCode(code));
    }
}
