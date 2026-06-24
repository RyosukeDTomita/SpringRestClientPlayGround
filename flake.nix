{
  description = "Spring Boot 4 study project – WebClient vs RestClient (JDK 21 + Gradle)";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixpkgs-unstable";
    flake-utils.url = "github:numtide/flake-utils";
    treefmt-nix.url = "github:numtide/treefmt-nix";
  };

  outputs = { self, nixpkgs, flake-utils, treefmt-nix }:
    flake-utils.lib.eachDefaultSystem (system:
      let
        pkgs = import nixpkgs { inherit system; };
        jarName = "spring-http-client-study-0.0.1-SNAPSHOT.jar";
        jarPath = ./build/libs/${jarName};

        treefmtEval = treefmt-nix.lib.evalModule pkgs {
          projectRootFile = "flake.nix";

          # Markdown
          # mdformat 本体は thematic break を `___` で出力する仕様で設定不可のため、
          # `---` で出力する mdformat-simple-breaks プラグインを同梱した独自パッケージを使う。
          # programs.mdformat は package 上書きを尊重しないため、settings.formatter で直接指定する。
          settings.formatter.mdformat = {
            command = "${pkgs.mdformat.withPlugins (ps: with ps; [ mdformat-simple-breaks ])}/bin/mdformat";
            includes = [ "*.md" ];
          };

          # Java
          programs.google-java-format.enable = true;
        };
      in {
        # --- フォーマッタ（nix fmt で一括実行）---
        formatter = treefmtEval.config.build.wrapper;

        # --- コンテナイメージ ---
        # 使い方（./deploy.sh で一括実行も可）:
        #   podman run -d --name mockserver -p 1080:8080 \
        #     -v ./mock/mappings:/home/wiremock/mappings:ro docker.io/wiremock/wiremock:latest
        #   gradle bootJar
        #   nix build .#container
        #   podman load < result
        #   podman run --rm --network=host spring-http-client-study:latest
        packages.container = pkgs.dockerTools.buildLayeredImage {
          name = "spring-http-client-study";
          tag = "latest";

          contents = [
            pkgs.jdk21
            # /tmp など基本ディレクトリ
            pkgs.dockerTools.fakeNss
          ];

          extraCommands = ''
            mkdir -p app tmp
            cp ${jarPath} app/app.jar
          '';

          config = {
            Cmd = [
              "${pkgs.jdk21}/bin/java"
              "-jar"
              "/app/app.jar"
            ];
            ExposedPorts = { "8080/tcp" = {}; };
            WorkingDir = "/app";
          };
        };

        # --- 開発シェル ---
        devShells.default = pkgs.mkShell {
          name = "spring-http-client-study";

          packages = with pkgs; [
            jdk21
            gradle
            git
            curl
            jq
            httpie
            bun
          ];

          JAVA_HOME = "${pkgs.jdk21}";

          # プロジェクト内にキャッシュ（~/.gradle を汚さない）
          GRADLE_USER_HOME = ".gradle-home";

          shellHook = ''
            echo "──────────────────────────────────────────────"
            echo " Spring HTTP Client Study Shell (WebClient vs RestClient)"
            echo " Java  : $(java -version 2>&1 | head -1)"
            echo " Gradle: $(gradle --version 2>/dev/null | grep '^Gradle' || echo 'not found')"
            if ! command -v podman &>/dev/null; then
              echo " Podman: NOT FOUND – install via OS package manager"
            else
              echo " Podman: $(podman --version)"
            fi
            echo ""
            echo " 起動手順:"
            echo "   ./deploy.sh          # Mock(WireMock)起動 + コンテナビルド + アプリ起動"
            echo "   ./stop.sh            # 全停止"
            echo " ローカル開発:"
            echo "   ./deploy.sh --mock-only   # Mockだけ起動"
            echo "   gradle bootRun            # アプリをローカル起動"
            echo "──────────────────────────────────────────────"
          '';
        };
      }
    );
}
