(ns isaac.tool.mcp.module-spec
  (:require
    [clojure.edn :as edn]
    [isaac.foundation.module.protocol]
    [isaac.tool.mcp.module :as sut]
    [speclj.core :refer [context describe it should should-be-nil should=]]))

(def manifest
  (edn/read-string (slurp "resources/isaac-manifest.edn")))

(describe "isaac.tool.mcp.module"

  (it "returns a module"
    (should (satisfies? isaac.foundation.module.protocol/Module (sut/create-module))))

  (it "contributes ensure-server! to the :isaac.agent/tool-providers berth"
    (should= 'isaac.tool.mcp.runtime/ensure-server!
             (get-in manifest [:isaac.agent/tool-providers :mcp :ensure!])))

  (it "contributes unavailable servers to the tool provider berth"
    (should= 'isaac.tool.mcp.runtime/unavailable-servers
             (get-in manifest [:isaac.agent/tool-providers :mcp :unavailable])))

  (it "declares a boot-reconciled MCP component for the entire server table"
    (should= {:path [:mcp] :impl "mcp" :factory 'isaac.tool.mcp.runtime/make}
             (get-in manifest [:isaac.config/component :mcp])))

  (context "config schema"

    (it "requires command on each server"
      (should= :string (get-in manifest [:isaac.config/schema :mcp :schema :value-spec :schema :command :type]))
      (should= [:present?] (get-in manifest [:isaac.config/schema :mcp :schema :value-spec :schema :command :validations])))

    (it "accepts optional timeout-ms as int"
      (should= :int (get-in manifest [:isaac.config/schema :mcp :schema :value-spec :schema :timeout-ms :type])))

    (it "does not put a factory on the table or value-spec (dotted error keys, not slot-bracket)"
      (should-be-nil (get-in manifest [:isaac.config/schema :mcp :schema :factory]))
      (should-be-nil (get-in manifest [:isaac.config/schema :mcp :schema :value-spec :factory])))
    )
  )
