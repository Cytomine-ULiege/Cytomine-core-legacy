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
import be.cytomine.security.SecUser
import be.cytomine.utils.ModelService
import be.cytomine.utils.Task
import grails.converters.JSON

import static org.springframework.security.acls.domain.BasePermission.READ


class PresetImageService extends ModelService {

    static transactional = true

    def cytomineService
    def securityACLService

    def currentDomain() {
        return PresetImage
    }

    def getStringParamsI18n(def domain) {
        return [domain.id, domain.preset.project.name, domain.image.instanceFilename]
    }

    PresetImage read(def id) {
        PresetImage pi = PresetImage.read(id)
        if (pi) {
            securityACLService.check(pi, READ)
        }

        return pi
    }

    def list(ImageInstance image) {
        return PresetImage.findAllByImage(image)
    }

    def add(def json) {
        securityACLService.check(json.preset, Preset, READ)

        SecUser currentUser = cytomineService.getCurrentUser()

        def preset = Preset.read(json.preset)
        def image = ImageInstance.read(json.image)
        def alreadyExist = PresetImage.findByPresetAndImage(preset, image)
        if (alreadyExist) {
            def jsonNewData = JSON.parse(alreadyExist.encodeAsJSON())
            jsonNewData.deleted = null
            return executeCommand(new EditCommand(user: currentUser), alreadyExist, jsonNewData)
        }

        return executeCommand(new AddCommand(user: currentUser), null, json)
    }

    def update(PresetImage domain, def jsonNewData) {
        securityACLService.check(domain.container(), READ)
        securityACLService.check(jsonNewData.preset, Preset, READ)
        securityACLService.checkisNotReadOnly(domain.container())

        return executeCommand(new EditCommand(user: cytomineService.getCurrentUser()), domain, jsonNewData)
    }

    def delete(PresetImage domain, Transaction transaction = null, Task task = null, boolean printMessage = true) {
        SecUser currentUser = cytomineService.getCurrentUser()
        securityACLService.checkFullOrRestrictedForOwner(domain.container(), currentUser)

        return executeCommand(new DeleteCommand(user: currentUser, transaction: transaction), domain, null)
    }
}
