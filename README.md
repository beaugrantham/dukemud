# DukeMUD

DukeMUD is a Java (21+) implementation of [CircleMUD 3.1](https://www.circlemud.org/).

## Build and run

    mvn package
    java -jar target/dukemud-1.1.0-SNAPSHOT.jar -d ./lib 4000

Code follows the Google Java Style Guide.  `mvn spotless:apply` formats the sources in place, `mvn spotless:check` only reports
unformatted files, and `mvn verify` runs the check.

`mvn test` runs the unit tests (JUnit 5, `src/test/java`); `mvn package` runs them too, and `-DskipTests` skips them.
Several compare DukeMUD with output of the real CircleMUD C code (`src/test/resources/golden`).

The command line matches CircleMUD's: `[-c] [-m] [-q] [-r] [-s] [-d pathname] [port #]`.

Point `-d` at a CircleMUD 3.1 `lib` directory, then connect with `telnet localhost 4000`.

### Docker

    docker build -t dukemud .
    docker run --rm -it -p 4000:4000 -v "$PWD/lib:/mud/lib" --user "$(id -u):$(id -g)" dukemud

The image contains only the server; mount your CircleMUD 3.1 `lib` at `/mud/lib`.  The server writes player, rent and
board files there, so run the container as the user who owns that directory (`--user`, as above).
Extra server options go after the image name, e.g. `docker run ... dukemud -q 4000`.

## Credits and license

DukeMUD is a derivative work of **CircleMUD 3.1**, which is Copyright (C) 1993, 94 by the Trustees of the Johns Hopkins University
and Copyright (C) 1994-2001 by The CircleMUD Group.  CircleMUD was created by Jeremy Elson, and it is in turn derived from **DikuMUD**, created by
Sebastian Hammer, Michael Seifert, Hans Henrik Staerfeldt, Tom Madsen and Katja Nyboe (Copyright (C) 1990, 1991).
Other portions are copyright their respective authors as noted in the CircleMUD ChangeLog and source files.

Use of this code is governed by the CircleMUD license and the DikuMUD license, reproduced unmodified in [`LICENSE`](LICENSE).
In short: you may not use it to make money or accept compensation of any kind, you must give the authors credit,
and you must comply with the DikuMUD license.  The original copyright notices from each C source file are preserved
at the top of the corresponding Java file.

If you run a game with DukeMUD, the license also requires that you keep the `credits` text file (shown by the `credits` command),
the `CIRCLEMUD` help entry, and the DikuMUD and CircleMUD creators' names in the login sequence, all of which ship in CircleMUD's `lib`.

The sample world, text and player files are CircleMUD's (or yours).
