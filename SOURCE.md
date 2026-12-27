# Source code of kojo.lu.se

The site consists of two programs, both free software. This is the code of the version that runs at Lund University:

- **Editor and web server:** this repository, branch [`lu-upgrade`](https://github.com/bjornregnell/kojojs-editor/tree/lu-upgrade)
- **Compiler, router and the Kojo library (AGPL 3):** [`kojojs-core`, branch `lu-upgrade`](https://github.com/bjornregnell/kojojs-core/tree/lu-upgrade)

Both are based on Lalit Pant's [kojojs-editor](https://github.com/litan/kojojs-editor) and [kojojs-core](https://github.com/litan/kojojs-core), which in
turn come from [ScalaFiddle](https://github.com/scalafiddle). The library versions are pinned in `project/Settings.scala` in each repository.
