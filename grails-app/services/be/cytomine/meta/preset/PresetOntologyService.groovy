package be.cytomine.meta.preset

/*
 * Copyright (c) 2009-2023. Authors: see NOTICE file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import be.cytomine.command.AddCommand
import be.cytomine.command.DeleteCommand
import be.cytomine.command.EditCommand
import be.cytomine.command.Transaction
import be.cytomine.image.ImageInstance
import be.cytomine.ontology.Term
import be.cytomine.security.SecUser
import be.cytomine.utils.ModelService
import be.cytomine.utils.Task
import grails.converters.JSON

import static org.springframework.security.acls.domain.BasePermission.READ


class PresetOntologyService extends ModelService {

    static transactional = true

    def cytomineService
    def securityACLService

    def currentDomain() {
        return PresetOntology
    }

    def getStringParamsI18n(def domain) {
        return [domain.id, domain.preset.project.name, domain.image.instanceFilename]
    }

    PresetOntology read(def id) {
        PresetOntology po = PresetOntology.read(id)
        if (po) {
            securityACLService.check(po, READ)
        }

        return po
    }

    def list(ImageInstance image) {
        return PresetOntology.findAllByImage(image)
    }

    def add(def json) {
        securityACLService.check(json.preset, Preset, READ)

        SecUser currentUser = cytomineService.getCurrentUser()

        def preset = Preset.read(json.preset)
        def image = ImageInstance.read(json.image)
        def term = Term.read(json.term)
        def alreadyExist = PresetOntology.findByPresetAndImageAndTerm(preset, image, term)
        if (alreadyExist) {
            def jsonNewData = JSON.parse(alreadyExist.encodeAsJSON())
            jsonNewData.deleted = null
            return executeCommand(new EditCommand(user: currentUser), alreadyExist, jsonNewData)
        }

        return executeCommand(new AddCommand(user: currentUser), null, json)
    }

    def update(PresetOntology domain, def jsonNewData) {
        securityACLService.check(domain.container(), READ)
        securityACLService.check(jsonNewData.preset, Preset, READ)
        securityACLService.checkisNotReadOnly(domain.container())

        return executeCommand(new EditCommand(user: cytomineService.getCurrentUser()), domain, jsonNewData)
    }

    def delete(PresetOntology domain, Transaction transaction = null, Task task = null, boolean printMessage = true) {
        SecUser currentUser = cytomineService.getCurrentUser()
        securityACLService.checkFullOrRestrictedForOwner(domain.container(), currentUser)

        return executeCommand(new DeleteCommand(user: currentUser, transaction: transaction), domain, null)
    }
}
