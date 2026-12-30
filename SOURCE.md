# Source code of kojo.lu.se

The site consists of two programs, both free software. This is the code of the version that runs at Lund University:

- **Editor and web server:** this repository, branch [`lund20`](https://github.com/bjornregnell/kojojs-editor/tree/lund20)
- **Compiler, router and the Kojo library (AGPL 3):** [`kojojs-core`, branch `lund20`](https://github.com/bjornregnell/kojojs-core/tree/lund20)

The test server https://kojo.bjornregnell.se runs a newer version of the editor and web server, branch [`lund25`](https://github.com/bjornregnell/kojojs-editor/tree/lund25), with the same compiler and router.

Both are based on Lalit Pant's [kojojs-editor](https://github.com/litan/kojojs-editor) and [kojojs-core](https://github.com/litan/kojojs-core), which in
turn come from [ScalaFiddle](https://github.com/scalafiddle). The library versions are pinned in `project/Settings.scala` in each repository.
